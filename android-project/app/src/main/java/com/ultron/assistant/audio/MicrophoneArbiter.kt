package com.ultron.assistant.audio

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

enum class MicOwner {
    NONE,
    NATIVE_TRIGGER,
    GEMINI_LIVE,
    LECTURE_RECORDER
}

class MicrophoneArbiter {
    private val mutex = Mutex()
    @Volatile
    var currentOwner: MicOwner = MicOwner.NONE
        private set

    suspend fun acquire(owner: MicOwner, forceTakeover: Boolean = false): Boolean = mutex.withLock {
        if (currentOwner == MicOwner.NONE || currentOwner == owner || forceTakeover) {
            currentOwner = owner
            true
        } else {
            false
        }
    }

    suspend fun release(owner: MicOwner) = mutex.withLock {
        if (currentOwner == owner) {
            currentOwner = MicOwner.NONE
        }
    }

    suspend fun forceRelease() = mutex.withLock {
        currentOwner = MicOwner.NONE
    }
}
