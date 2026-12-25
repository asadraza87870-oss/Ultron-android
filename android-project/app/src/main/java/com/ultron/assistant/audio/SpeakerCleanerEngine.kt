package com.ultron.assistant.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin

class SpeakerCleanerEngine {
    suspend fun playEjectionPulse(durationSec: Int = 8): String = withContext(Dispatchers.Default) {
        val safeDuration = durationSec.coerceIn(2, 30)
        val sampleRate = 44_100
        val totalSamples = sampleRate * safeDuration
        val buffer = ShortArray(totalSamples)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            // 165Hz acoustic carrier modulated gently for dust/water ejection
            val mod = 0.72 + 0.28 * sin(2.0 * PI * 2.5 * t)
            val sample = sin(2.0 * PI * AudioConfig.SPEAKER_EJECT_FREQUENCY_HZ * t) * mod
            buffer[i] = (sample * Short.MAX_VALUE * 0.92).toInt().toShort()
        }

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(buffer.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        runCatching {
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(safeDuration * 1000L)
            track.stop()
        }
        track.release()
        "165Hz speaker ejection pulse completed for ${safeDuration}s."
    }
}
