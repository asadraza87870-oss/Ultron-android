package com.ultron.assistant

import com.ultron.assistant.audio.AudioConfig
import com.ultron.assistant.data.SecurePrefsManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurePrefsDefaultsTest {
    @Test
    fun verifiesZephyrDefaultUnlockedSpeedAndKeyMasking() {
        assertEquals("Zephyr", SecurePrefsManager.DEFAULT_VOICE)
        assertEquals("Zephyr", SecurePrefsManager.ALLOWED_VOICES.first())
        assertEquals(8, SecurePrefsManager.ALLOWED_VOICES.size)
        assertEquals("Asad", SecurePrefsManager.DEFAULT_PROFILE_NAME)
        assertEquals("Boss", SecurePrefsManager.DEFAULT_GREETING)
        assertEquals(1.0f, AudioConfig.DEFAULT_SPEED, 0.001f)
        assertEquals(0.8f, AudioConfig.MIN_SPEED, 0.001f)
        assertEquals(1.5f, AudioConfig.MAX_SPEED, 0.001f)
        assertTrue(SecurePrefsManager.maskApiKey("AIzaSyABC123XYZ9").endsWith("XYZ9"))
        assertTrue(SecurePrefsManager.maskApiKey("AIzaSyABC123XYZ9").startsWith("........"))
        assertEquals("", SecurePrefsManager.maskApiKey(""))
    }
}
