package com.ultron.assistant.audio

object AudioConfig {
    const val INPUT_SAMPLE_RATE = 16_000
    const val OUTPUT_SAMPLE_RATE = 24_000
    const val CHANNELS = 1
    const val BYTES_PER_SAMPLE = 2

    // 20 ms chunk at 16 kHz mono 16-bit PCM = 640 bytes
    const val INPUT_CHUNK_MS = 20
    const val INPUT_CHUNK_BYTES = (INPUT_SAMPLE_RATE / 1000) * INPUT_CHUNK_MS * BYTES_PER_SAMPLE

    // Mute initial chime window so start tone does not echo back into Gemini Live
    const val START_MUTE_WINDOW_MS = 180L

    // Unlocked playback speed bounds (default 1.0x, never locked)
    const val DEFAULT_SPEED = 1.0f
    const val MIN_SPEED = 0.8f
    const val MAX_SPEED = 1.5f

    // Whisper RMS detection threshold (normalized 0f..1f)
    const val WHISPER_RMS_THRESHOLD = 0.045f

    // Gemini Live silence timeout returning cleanly to STANDBY
    const val SILENCE_TIMEOUT_MS = 10_000L

    // Speaker dust/water ejector pulse frequency
    const val SPEAKER_EJECT_FREQUENCY_HZ = 165.0
}
