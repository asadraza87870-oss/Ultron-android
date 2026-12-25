package com.ultron.assistant.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.NoiseSuppressor
import android.os.Process
import android.util.Base64
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.sqrt

class AudioCaptureEngine(
    private val onPcmChunkBase64: (String) -> Unit,
    private val onRawPcmChunk: ((ByteArray, Int) -> Unit)? = null
) {
    private val isRecording = AtomicBoolean(false)
    private var captureThread: Thread? = null
    private var audioRecord: AudioRecord? = null
    private var echoCanceler: AcousticEchoCanceler? = null
    private var noiseSuppressor: NoiseSuppressor? = null

    private val _audioLevel = MutableStateFlow(0f)
    val audioLevel: StateFlow<Float> = _audioLevel

    private val _isWhispering = MutableStateFlow(false)
    val isWhispering: StateFlow<Boolean> = _isWhispering

    @SuppressLint("MissingPermission")
    fun start(): Boolean {
        if (isRecording.getAndSet(true)) return true

        val minBuf = AudioRecord.getMinBufferSize(
            AudioConfig.INPUT_SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(AudioConfig.INPUT_CHUNK_BYTES * 4)

        val record = tryOpenRecord(MediaRecorder.AudioSource.VOICE_COMMUNICATION, minBuf)
            ?: tryOpenRecord(MediaRecorder.AudioSource.MIC, minBuf)

        if (record == null || record.state != AudioRecord.STATE_INITIALIZED) {
            isRecording.set(false)
            return false
        }

        audioRecord = record
        enableHardwareEffects(record.audioSessionId)
        record.startRecording()

        val startTimeMs = System.currentTimeMillis()
        captureThread = Thread({
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
            val buffer = ByteArray(AudioConfig.INPUT_CHUNK_BYTES)
            while (isRecording.get()) {
                val read = record.read(buffer, 0, buffer.size)
                if (read > 0) {
                    val rms = computeRms(buffer, read)
                    _audioLevel.value = rms
                    _isWhispering.value = rms in 0.008f..AudioConfig.WHISPER_RMS_THRESHOLD

                    val pastMuteWindow = System.currentTimeMillis() - startTimeMs >= AudioConfig.START_MUTE_WINDOW_MS
                    if (pastMuteWindow) {
                        val b64 = Base64.encodeToString(buffer, 0, read, Base64.NO_WRAP)
                        onPcmChunkBase64(b64)
                        onRawPcmChunk?.invoke(buffer.copyOf(read), read)
                    }
                }
            }
        }, "UltronAudioCapture").also { it.start() }

        return true
    }

    fun stop() {
        isRecording.set(false)
        captureThread?.join(300)
        captureThread = null
        releaseEffects()
        runCatching {
            audioRecord?.stop()
            audioRecord?.release()
        }
        audioRecord = null
        _audioLevel.value = 0f
        _isWhispering.value = false
    }

    @SuppressLint("MissingPermission")
    private fun tryOpenRecord(source: Int, bufferSize: Int): AudioRecord? {
        return runCatching {
            AudioRecord(
                source,
                AudioConfig.INPUT_SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize
            )
        }.getOrNull()?.takeIf { it.state == AudioRecord.STATE_INITIALIZED }
    }

    private fun enableHardwareEffects(sessionId: Int) {
        if (AcousticEchoCanceler.isAvailable()) {
            echoCanceler = runCatching {
                AcousticEchoCanceler.create(sessionId)?.apply { enabled = true }
            }.getOrNull()
        }
        if (NoiseSuppressor.isAvailable()) {
            noiseSuppressor = runCatching {
                NoiseSuppressor.create(sessionId)?.apply { enabled = true }
            }.getOrNull()
        }
    }

    private fun releaseEffects() {
        runCatching { echoCanceler?.release() }
        runCatching { noiseSuppressor?.release() }
        echoCanceler = null
        noiseSuppressor = null
    }

    private fun computeRms(data: ByteArray, length: Int): Float {
        var sum = 0.0
        var count = 0
        var i = 0
        while (i + 1 < length) {
            val sample = ((data[i + 1].toInt() shl 8) or (data[i].toInt() and 0xFF)).toShort()
            val normalized = sample / 32768.0
            sum += normalized * normalized
            count++
            i += 2
        }
        if (count == 0) return 0f
        return (sqrt(sum / count) * 2.6).toFloat().coerceIn(0f, 1f)
    }
}
