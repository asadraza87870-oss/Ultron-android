package com.ultron.assistant.live

import android.util.Base64
import com.ultron.assistant.audio.AudioCaptureEngine
import com.ultron.assistant.audio.AudioConfig
import com.ultron.assistant.audio.AudioPlaybackEngine
import com.ultron.assistant.audio.AudioSessionRouter
import com.ultron.assistant.audio.MicOwner
import com.ultron.assistant.audio.MicrophoneArbiter
import com.ultron.assistant.data.SecurePrefsManager
import com.ultron.assistant.profile.PromptBuilder
import com.ultron.assistant.tools.ToolDeclarations
import com.ultron.assistant.tools.ToolDispatcher
import com.ultron.assistant.ui.orb.OrbState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.pow

class GeminiSessionController(
    private val scope: CoroutineScope,
    private val prefs: SecurePrefsManager,
    private val arbiter: MicrophoneArbiter,
    private val audioPlayback: AudioPlaybackEngine,
    private val audioRouter: AudioSessionRouter,
    private val toolDispatcher: ToolDispatcher,
    private val liveClient: GeminiLiveClient = GeminiLiveClient(),
    private val onSubtitleUpdate: (String) -> Unit = {}
) {
    private val _orbState = MutableStateFlow(OrbState.STANDBY)
    val orbState: StateFlow<OrbState> = _orbState

    private val _statusLine = MutableStateFlow("standby")
    val statusLine: StateFlow<String> = _statusLine

    private val _audioLevel = MutableStateFlow(0f)
    val audioLevel: StateFlow<Float> = _audioLevel

    private val _lastLatencyMs = MutableStateFlow(0L)
    val lastLatencyMs: StateFlow<Long> = _lastLatencyMs

    private val _isSessionActive = MutableStateFlow(false)
    val isSessionActive: StateFlow<Boolean> = _isSessionActive

    private val _connectionTestResult = MutableStateFlow("")
    val connectionTestResult: StateFlow<String> = _connectionTestResult

    private var captureEngine: AudioCaptureEngine? = null
    private var silenceTimerJob: Job? = null
    private var levelCollectorJob: Job? = null
    private var retryCount = 0
    private var lastActivityMs = 0L
    private var visionEnabled = false

    fun startSession(initialPrompt: String? = null, enableVision: Boolean = false) {
        val apiKey = prefs.getApiKey()
        if (apiKey.isBlank()) {
            _statusLine.value = "add your api key in settings"
            _orbState.value = OrbState.STANDBY
            return
        }

        visionEnabled = enableVision
        retryCount = 0
        connectInternal(apiKey, initialPrompt)
    }

    fun testApiKey(candidateKey: String) {
        val key = candidateKey.ifBlank { prefs.getApiKey() }
        if (key.isBlank()) {
            _connectionTestResult.value = "paste an api key first"
            return
        }
        _connectionTestResult.value = "testing websocket..."
        val testClient = GeminiLiveClient()
        testClient.connect(
            apiKey = key,
            modelId = prefs.getFallbackModel(),
            voiceName = prefs.getVoiceName(),
            systemInstruction = "Respond ready.",
            functionDeclarations = ToolDeclarations.emptyArray(),
            listener = object : GeminiLiveListener {
                override fun onSetupComplete(latencyMs: Long) {
                    _lastLatencyMs.value = latencyMs
                    _connectionTestResult.value = "ok — setupcomplete (${latencyMs}ms)"
                    testClient.disconnect()
                }
                override fun onAudioPcm24k(base64Pcm: String) = Unit
                override fun onOutputTranscript(text: String) = Unit
                override fun onInputTranscript(text: String) = Unit
                override fun onInterrupted() = Unit
                override fun onTurnComplete() = Unit
                override fun onToolCalls(calls: List<ToolCallRequest>) = Unit
                override fun onGoAway() = Unit
                override fun onError(code: Int, message: String) {
                    _connectionTestResult.value = message.lowercase()
                }
                override fun onClosed(code: Int, reason: String) = Unit
            }
        )
    }

    fun previewVoice(voiceName: String) {
        val key = prefs.getApiKey()
        if (key.isBlank()) {
            audioPlayback.setSpeed(prefs.getVoiceSpeed())
            audioPlayback.speakLocal("Ready Boss. This is $voiceName voice at ${prefs.getVoiceSpeed()} speed.")
            return
        }
        val previewClient = GeminiLiveClient()
        previewClient.connect(
            apiKey = key,
            modelId = prefs.getFallbackModel(),
            voiceName = voiceName,
            systemInstruction = "You are Ultron. Speak one short greeting addressing the user as Boss.",
            functionDeclarations = ToolDeclarations.emptyArray(),
            listener = object : GeminiLiveListener {
                override fun onSetupComplete(latencyMs: Long) {
                    previewClient.sendTextTurn("Say a crisp one-line hello to Boss Asad using your $voiceName voice.")
                }
                override fun onAudioPcm24k(base64Pcm: String) {
                    val bytes = Base64.decode(base64Pcm, Base64.DEFAULT)
                    audioPlayback.setSpeed(prefs.getVoiceSpeed())
                    audioPlayback.enqueuePcm24k(bytes)
                }
                override fun onOutputTranscript(text: String) = Unit
                override fun onInputTranscript(text: String) = Unit
                override fun onInterrupted() = Unit
                override fun onTurnComplete() {
                    scope.launch {
                        delay(600)
                        previewClient.disconnect()
                    }
                }
                override fun onToolCalls(calls: List<ToolCallRequest>) = Unit
                override fun onGoAway() = Unit
                override fun onError(code: Int, message: String) {
                    audioPlayback.speakLocal("Ready Boss. Previewing $voiceName.")
                }
                override fun onClosed(code: Int, reason: String) = Unit
            }
        )
    }

    fun sendVisionFrame(base64Jpeg: String) {
        if (_isSessionActive.value) {
            liveClient.sendImageFrame(base64Jpeg)
            touchActivity()
        }
    }

    fun setVisionActive(active: Boolean) {
        visionEnabled = active
        if (_isSessionActive.value) {
            _orbState.value = if (active) OrbState.VISION_ACTIVE else OrbState.LISTENING
            _statusLine.value = if (active) "vision active" else "listening"
        }
    }

    fun stopSession() {
        silenceTimerJob?.cancel()
        levelCollectorJob?.cancel()
        captureEngine?.stop()
        captureEngine = null
        audioPlayback.interrupt()
        audioRouter.abandonFocus()
        liveClient.disconnect()
        _isSessionActive.value = false
        _audioLevel.value = 0f
        _orbState.value = OrbState.STANDBY
        _statusLine.value = "standby"
        scope.launch { arbiter.release(MicOwner.GEMINI_LIVE) }
    }

    private fun connectInternal(apiKey: String, initialPrompt: String?) {
        scope.launch {
            arbiter.acquire(MicOwner.GEMINI_LIVE, forceTakeover = true)
            audioRouter.requestVoiceFocus()
            audioPlayback.setSpeed(prefs.getVoiceSpeed())
            audioPlayback.start()

            _isSessionActive.value = true
            _orbState.value = OrbState.THINKING
            _statusLine.value = "connecting"

            val sysPrompt = PromptBuilder.build(
                userName = prefs.getProfileName(),
                greetingTitle = prefs.getGreetingTitle(),
                languageMode = prefs.getLanguageMode(),
                personalityMode = prefs.getPersonalityMode()
            )

            liveClient.connect(
                apiKey = apiKey,
                modelId = prefs.getFallbackModel(),
                voiceName = prefs.getVoiceName(),
                systemInstruction = sysPrompt,
                functionDeclarations = ToolDeclarations.buildAll(),
                listener = object : GeminiLiveListener {
                    override fun onSetupComplete(latencyMs: Long) {
                        retryCount = 0
                        _lastLatencyMs.value = latencyMs
                        startMicStreaming()
                        _orbState.value = if (visionEnabled) OrbState.VISION_ACTIVE else OrbState.LISTENING
                        _statusLine.value = if (visionEnabled) "vision active" else "listening"
                        touchActivity()
                        startSilenceWatchdog()
                        if (!initialPrompt.isNullOrBlank()) {
                            liveClient.sendTextTurn(initialPrompt)
                        }
                    }

                    override fun onAudioPcm24k(base64Pcm: String) {
                        touchActivity()
                        _orbState.value = OrbState.SPEAKING
                        _statusLine.value = "speaking"
                        val pcm = Base64.decode(base64Pcm, Base64.DEFAULT)
                        audioPlayback.enqueuePcm24k(pcm)
                    }

                    override fun onOutputTranscript(text: String) {
                        touchActivity()
                        onSubtitleUpdate(text)
                    }

                    override fun onInputTranscript(text: String) {
                        touchActivity()
                        if (text.contains("lock down", ignoreCase = true) || text.contains("stop", ignoreCase = true)) {
                            audioPlayback.interrupt()
                        }
                    }

                    override fun onInterrupted() {
                        audioPlayback.interrupt()
                        _orbState.value = if (visionEnabled) OrbState.VISION_ACTIVE else OrbState.LISTENING
                        _statusLine.value = "listening"
                    }

                    override fun onTurnComplete() {
                        touchActivity()
                        _orbState.value = if (visionEnabled) OrbState.VISION_ACTIVE else OrbState.LISTENING
                        _statusLine.value = if (visionEnabled) "vision active" else "listening"
                    }

                    override fun onToolCalls(calls: List<ToolCallRequest>) {
                        touchActivity()
                        _orbState.value = OrbState.THINKING
                        _statusLine.value = "thinking"
                        scope.launch(Dispatchers.IO) {
                            calls.forEach { call ->
                                val result = toolDispatcher.dispatch(call.name, call.args)
                                liveClient.sendToolResponse(call.id, call.name, result)
                            }
                        }
                    }

                    override fun onGoAway() {
                        scheduleReconnect(apiKey, initialPrompt)
                    }

                    override fun onError(code: Int, message: String) {
                        if (code in listOf(401, 403, 1007)) {
                            stopSession()
                            _statusLine.value = message.lowercase()
                        } else {
                            scheduleReconnect(apiKey, initialPrompt)
                        }
                    }

                    override fun onClosed(code: Int, reason: String) {
                        if (_isSessionActive.value && code != 1000 && code != 1007) {
                            scheduleReconnect(apiKey, initialPrompt)
                        }
                    }
                }
            )
        }
    }

    private fun startMicStreaming() {
        captureEngine?.stop()
        val engine = AudioCaptureEngine(
            onPcmChunkBase64 = { b64 ->
                liveClient.sendAudioChunk(b64)
            }
        )
        captureEngine = engine
        engine.start()

        levelCollectorJob?.cancel()
        levelCollectorJob = scope.launch {
            engine.audioLevel.collect { micLevel ->
                val activeLevel = if (_orbState.value == OrbState.SPEAKING) {
                    audioPlayback.playbackLevel.value
                } else {
                    micLevel
                }
                _audioLevel.value = activeLevel
                if (micLevel > 0.08f) touchActivity()
                if (engine.isWhispering.value) {
                    audioRouter.setWhisperDucking(true)
                }
            }
        }
    }

    private fun scheduleReconnect(apiKey: String, initialPrompt: String?) {
        if (!_isSessionActive.value) return
        if (retryCount >= 2) {
            stopSession()
            _statusLine.value = "standby"
            return
        }
        retryCount++
        val backoffMs = (450.0 * 2.0.pow(retryCount - 1)).toLong()
        scope.launch {
            delay(backoffMs)
            if (_isSessionActive.value) {
                connectInternal(apiKey, initialPrompt)
            }
        }
    }

    private fun touchActivity() {
        lastActivityMs = System.currentTimeMillis()
    }

    private fun startSilenceWatchdog() {
        silenceTimerJob?.cancel()
        silenceTimerJob = scope.launch {
            while (_isSessionActive.value) {
                delay(1000L)
                val idleMs = System.currentTimeMillis() - lastActivityMs
                if (!visionEnabled && idleMs >= AudioConfig.SILENCE_TIMEOUT_MS && !audioPlayback.isSpeaking.value) {
                    stopSession()
                    break
                }
            }
        }
    }
}
