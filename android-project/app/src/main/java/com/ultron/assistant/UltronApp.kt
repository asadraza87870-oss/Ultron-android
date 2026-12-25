package com.ultron.assistant

import android.app.Application
import com.ultron.assistant.audio.AudioPlaybackEngine
import com.ultron.assistant.audio.AudioSessionRouter
import com.ultron.assistant.audio.MicrophoneArbiter
import com.ultron.assistant.data.SecurePrefsManager
import com.ultron.assistant.data.UltronDatabase
import com.ultron.assistant.live.GeminiSessionController
import com.ultron.assistant.profile.memory.MemoryRepository
import com.ultron.assistant.tools.ToolDispatcher
import com.ultron.assistant.tools.pro.EmergencySosController
import com.ultron.assistant.vision.ScreenVisionEngine
import com.ultron.assistant.wake.HardwareTriggerMonitor
import com.ultron.assistant.wake.NativeSpeechTrigger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class UltronApp : Application() {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    lateinit var prefs: SecurePrefsManager
        private set
    lateinit var database: UltronDatabase
        private set
    lateinit var memoryRepo: MemoryRepository
        private set
    lateinit var arbiter: MicrophoneArbiter
        private set
    lateinit var audioPlayback: AudioPlaybackEngine
        private set
    lateinit var audioRouter: AudioSessionRouter
        private set
    lateinit var screenVision: ScreenVisionEngine
        private set
    lateinit var toolDispatcher: ToolDispatcher
        private set
    lateinit var sessionController: GeminiSessionController
        private set
    lateinit var nativeTrigger: NativeSpeechTrigger
        private set
    lateinit var hardwareTrigger: HardwareTriggerMonitor
        private set

    override fun onCreate() {
        super.onCreate()
        prefs = SecurePrefsManager(this)
        database = UltronDatabase.getInstance(this)
        memoryRepo = MemoryRepository(this)
        arbiter = MicrophoneArbiter()
        audioPlayback = AudioPlaybackEngine(this, prefs.getVoiceSpeed())
        audioRouter = AudioSessionRouter(this).apply { register() }

        screenVision = ScreenVisionEngine(this) { base64Jpeg ->
            sessionController.sendVisionFrame(base64Jpeg)
        }

        toolDispatcher = ToolDispatcher(
            context = this,
            db = database,
            prefs = prefs,
            memoryRepo = memoryRepo,
            audioPlayback = audioPlayback,
            screenVision = screenVision
        )

        sessionController = GeminiSessionController(
            scope = appScope,
            prefs = prefs,
            arbiter = arbiter,
            audioPlayback = audioPlayback,
            audioRouter = audioRouter,
            toolDispatcher = toolDispatcher
        )

        nativeTrigger = NativeSpeechTrigger(
            context = this,
            scope = appScope,
            arbiter = arbiter,
            getWakePhrases = { prefs.getWakePhrases() },
            onWakeDetected = { sessionController.startSession() }
        )

        val sos = EmergencySosController(this)
        hardwareTrigger = HardwareTriggerMonitor(
            context = this,
            isShakeEnabled = { prefs.isShakeEnabled() },
            isBackTapEnabled = { prefs.isBackTapEnabled() },
            onQuickWake = { sessionController.startSession() },
            onEmergencyTripleTap = { sos.sendSosSms("") }
        )
    }

    fun startBackgroundTriggers() {
        if (prefs.isWakeWordEnabled()) nativeTrigger.start()
        hardwareTrigger.start()
    }

    override fun onTerminate() {
        nativeTrigger.stop()
        hardwareTrigger.stop()
        screenVision.stop()
        sessionController.stopSession()
        audioRouter.unregister()
        audioPlayback.release()
        super.onTerminate()
    }
}
