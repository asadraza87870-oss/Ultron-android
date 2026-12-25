package com.ultron.assistant.wake

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.ultron.assistant.audio.MicOwner
import com.ultron.assistant.audio.MicrophoneArbiter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// Zero-Extra-Engine native wake detector using built-in Android SpeechRecognizer (0 MB bloat).
class NativeSpeechTrigger(
    private val context: Context,
    private val scope: CoroutineScope,
    private val arbiter: MicrophoneArbiter,
    private val getWakePhrases: () -> List<String>,
    private val onWakeDetected: (String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    @Volatile
    private var active = false

    fun start() {
        if (active) return
        if (!SpeechRecognizer.isRecognitionAvailable(context)) return
        active = true
        mainHandler.post { initAndListen() }
    }

    fun stop() {
        active = false
        mainHandler.post {
            runCatching {
                recognizer?.cancel()
                recognizer?.destroy()
            }
            recognizer = null
        }
        scope.launch { arbiter.release(MicOwner.NATIVE_TRIGGER) }
    }

    private fun initAndListen() {
        if (!active) return
        scope.launch {
            val acquired = arbiter.acquire(MicOwner.NATIVE_TRIGGER)
            if (!acquired) {
                mainHandler.postDelayed({ initAndListen() }, 1500L)
                return@launch
            }
            mainHandler.post {
                if (!active) return@post
                recognizer?.destroy()
                recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) = Unit
                        override fun onBeginningOfSpeech() = Unit
                        override fun onRmsChanged(rmsdB: Float) = Unit
                        override fun onBufferReceived(buffer: ByteArray?) = Unit
                        override fun onEndOfSpeech() = Unit

                        override fun onError(error: Int) {
                            if (active) mainHandler.postDelayed({ initAndListen() }, 900L)
                        }

                        override fun onResults(results: Bundle?) {
                            handleMatches(results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION))
                        }

                        override fun onPartialResults(partialResults: Bundle?) {
                            handleMatches(partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION))
                        }

                        override fun onEvent(eventType: Int, params: Bundle?) = Unit
                    })
                }
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
                }
                runCatching { recognizer?.startListening(intent) }
            }
        }
    }

    private fun handleMatches(matches: ArrayList<String>?) {
        val text = matches?.joinToString(" ")?.lowercase()?.trim().orEmpty()
        if (text.isBlank()) {
            if (active) mainHandler.postDelayed({ initAndListen() }, 500L)
            return
        }
        val phrases = getWakePhrases()
        val matched = phrases.any { phrase -> phrase.isNotBlank() && text.contains(phrase.lowercase()) }
        if (matched) {
            stop()
            onWakeDetected(text)
        } else if (active) {
            mainHandler.postDelayed({ initAndListen() }, 400L)
        }
    }
}
