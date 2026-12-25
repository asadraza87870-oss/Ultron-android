package com.ultron.assistant.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.PlaybackParams
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.sqrt

class AudioPlaybackEngine(
    context: Context,
    initialSpeed: Float = AudioConfig.DEFAULT_SPEED
) {
    private data class AudioChunk(val generation: Int, val pcm: ByteArray)

    private val queue = LinkedBlockingQueue<AudioChunk>()
    private val generation = AtomicInteger(0)
    private val running = AtomicBoolean(false)
    private var workerThread: Thread? = null
    private var track: AudioTrack? = null
    private var tts: TextToSpeech? = null

    @Volatile
    private var speed: Float = initialSpeed.coerceIn(AudioConfig.MIN_SPEED, AudioConfig.MAX_SPEED)

    private val _playbackLevel = MutableStateFlow(0f)
    val playbackLevel: StateFlow<Float> = _playbackLevel

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.forLanguageTag("en-IN")
                tts?.setSpeechRate(speed)
            }
        }
    }

    fun start() {
        if (running.getAndSet(true)) return
        val minBuf = AudioTrack.getMinBufferSize(
            AudioConfig.OUTPUT_SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(AudioConfig.OUTPUT_SAMPLE_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
            .build()
            .apply {
                applyPlaybackSpeed(this, speed)
                play()
            }

        workerThread = Thread({
            while (running.get()) {
                val item = try {
                    queue.take()
                } catch (_: InterruptedException) {
                    continue
                }
                if (item.generation != generation.get()) continue
                _isSpeaking.value = true
                _playbackLevel.value = computeRms(item.pcm)
                track?.write(item.pcm, 0, item.pcm.size)
                if (queue.isEmpty()) {
                    _isSpeaking.value = false
                    _playbackLevel.value = 0f
                }
            }
        }, "UltronAudioPlayback").also { it.start() }
    }

    fun enqueuePcm24k(pcmBytes: ByteArray) {
        if (!running.get()) start()
        queue.offer(AudioChunk(generation.get(), pcmBytes))
    }

    fun setSpeed(newSpeed: Float) {
        val clamped = newSpeed.coerceIn(AudioConfig.MIN_SPEED, AudioConfig.MAX_SPEED)
        speed = clamped
        track?.let { applyPlaybackSpeed(it, clamped) }
        tts?.setSpeechRate(clamped)
    }

    fun getSpeed(): Float = speed

    // Immediate barge-in interruption: increment generation, drain queue, pause -> flush -> play
    fun interrupt() {
        generation.incrementAndGet()
        queue.clear()
        runCatching {
            track?.pause()
            track?.flush()
            track?.play()
        }
        tts?.stop()
        _isSpeaking.value = false
        _playbackLevel.value = 0f
    }

    fun speakLocal(text: String) {
        tts?.setSpeechRate(speed)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ultron_tts_${System.currentTimeMillis()}")
    }

    fun stopLocalTts() {
        tts?.stop()
    }

    fun release() {
        running.set(false)
        workerThread?.interrupt()
        workerThread?.join(300)
        workerThread = null
        queue.clear()
        runCatching {
            track?.stop()
            track?.release()
        }
        track = null
        tts?.shutdown()
        tts = null
        _isSpeaking.value = false
        _playbackLevel.value = 0f
    }

    private fun applyPlaybackSpeed(audioTrack: AudioTrack, targetSpeed: Float) {
        runCatching {
            val params = PlaybackParams().setSpeed(targetSpeed)
            audioTrack.playbackParams = params
        }
    }

    private fun computeRms(data: ByteArray): Float {
        var sum = 0.0
        var count = 0
        var i = 0
        while (i + 1 < data.size) {
            val sample = ((data[i + 1].toInt() shl 8) or (data[i].toInt() and 0xFF)).toShort()
            val norm = sample / 32768.0
            sum += norm * norm
            count++
            i += 2
        }
        if (count == 0) return 0f
        return (sqrt(sum / count) * 2.8).toFloat().coerceIn(0f, 1f)
    }
}
