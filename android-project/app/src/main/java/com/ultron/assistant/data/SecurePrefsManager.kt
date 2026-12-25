package com.ultron.assistant.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.ultron.assistant.audio.AudioConfig
import com.ultron.assistant.live.GeminiLiveModels

class SecurePrefsManager(context: Context) {
    private val prefs: SharedPreferences = createEncryptedPrefs(context)

    companion object {
        const val DEFAULT_VOICE = "Zephyr"
        const val DEFAULT_PROFILE_NAME = "Asad"
        const val DEFAULT_GREETING = "Boss"
        val ALLOWED_VOICES = listOf(
            "Zephyr", "Kore", "Aoede", "Charon", "Fenrir", "Puck", "Leda", "Orus"
        )

        fun maskApiKey(raw: String): String {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return ""
            return if (trimmed.length <= 4) "........$trimmed"
            else "........${trimmed.takeLast(4)}"
        }

        private const val KEY_API_KEY = "gemini_api_key"
        private const val KEY_VOICE = "voice_name"
        private const val KEY_SPEED = "voice_speed"
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_ULTRA_DIM = "ultra_dim"
        private const val KEY_WAKE_WORD = "wake_word_enabled"
        private const val KEY_SHAKE = "shake_trigger_enabled"
        private const val KEY_BACK_TAP = "back_tap_enabled"
        private const val KEY_PROFILE_NAME = "profile_name"
        private const val KEY_GREETING = "greeting_title"
        private const val KEY_LANGUAGE = "language_mode"
        private const val KEY_PERSONALITY = "personality_mode"
        private const val KEY_FALLBACK_MODEL = "fallback_model"
        private const val KEY_ORB_SCALE = "orb_scale"
        private const val KEY_ORB_ROTATION = "orb_rotation_speed"
        private const val KEY_CUSTOM_NICKNAME = "custom_wake_nickname"
        private const val KEY_GUEST_MODE = "guest_mode"
        private const val KEY_PRIVACY_SHIELD = "privacy_shield"
    }

    private fun createEncryptedPrefs(context: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(context.applicationContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            context.applicationContext,
            "ultron_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun getApiKey(): String = prefs.getString(KEY_API_KEY, "").orEmpty()
    fun getMaskedApiKey(): String = maskApiKey(getApiKey())
    fun setApiKey(key: String) = prefs.edit().putString(KEY_API_KEY, key.trim()).apply()
    fun clearApiKey() = prefs.edit().remove(KEY_API_KEY).apply()

    fun getVoiceName(): String {
        val stored = prefs.getString(KEY_VOICE, DEFAULT_VOICE) ?: DEFAULT_VOICE
        return ALLOWED_VOICES.firstOrNull { it.equals(stored, ignoreCase = true) } ?: DEFAULT_VOICE
    }

    fun setVoiceName(name: String) {
        val resolved = ALLOWED_VOICES.firstOrNull { it.equals(name, ignoreCase = true) } ?: DEFAULT_VOICE
        prefs.edit().putString(KEY_VOICE, resolved).apply()
    }

    fun getVoiceSpeed(): Float =
        prefs.getFloat(KEY_SPEED, AudioConfig.DEFAULT_SPEED)
            .coerceIn(AudioConfig.MIN_SPEED, AudioConfig.MAX_SPEED)

    fun setVoiceSpeed(speed: Float) =
        prefs.edit().putFloat(KEY_SPEED, speed.coerceIn(AudioConfig.MIN_SPEED, AudioConfig.MAX_SPEED)).apply()

    fun isDarkTheme(): Boolean = prefs.getBoolean(KEY_DARK_THEME, true)
    fun setDarkTheme(dark: Boolean) = prefs.edit().putBoolean(KEY_DARK_THEME, dark).apply()

    fun isUltraDimMode(): Boolean = prefs.getBoolean(KEY_ULTRA_DIM, false)
    fun setUltraDimMode(dim: Boolean) = prefs.edit().putBoolean(KEY_ULTRA_DIM, dim).apply()

    fun isWakeWordEnabled(): Boolean = prefs.getBoolean(KEY_WAKE_WORD, true)
    fun setWakeWordEnabled(enabled: Boolean) = prefs.edit().putBoolean(KEY_WAKE_WORD, enabled).apply()

    fun isShakeEnabled(): Boolean = prefs.getBoolean(KEY_SHAKE, true)
    fun setShakeEnabled(enabled: Boolean) = prefs.edit().putBoolean(KEY_SHAKE, enabled).apply()

    fun isBackTapEnabled(): Boolean = prefs.getBoolean(KEY_BACK_TAP, false)
    fun setBackTapEnabled(enabled: Boolean) = prefs.edit().putBoolean(KEY_BACK_TAP, enabled).apply()

    fun getProfileName(): String = prefs.getString(KEY_PROFILE_NAME, DEFAULT_PROFILE_NAME) ?: DEFAULT_PROFILE_NAME
    fun setProfileName(name: String) = prefs.edit().putString(KEY_PROFILE_NAME, name.ifBlank { DEFAULT_PROFILE_NAME }).apply()

    fun getGreetingTitle(): String = prefs.getString(KEY_GREETING, DEFAULT_GREETING) ?: DEFAULT_GREETING
    fun setGreetingTitle(title: String) = prefs.edit().putString(KEY_GREETING, title.ifBlank { DEFAULT_GREETING }).apply()

    fun getLanguageMode(): String = prefs.getString(KEY_LANGUAGE, "auto") ?: "auto"
    fun setLanguageMode(mode: String) = prefs.edit().putString(KEY_LANGUAGE, mode.ifBlank { "auto" }).apply()

    fun getPersonalityMode(): String = prefs.getString(KEY_PERSONALITY, "Pro Tech Assistant") ?: "Pro Tech Assistant"
    fun setPersonalityMode(mode: String) = prefs.edit().putString(KEY_PERSONALITY, mode).apply()

    fun getFallbackModel(): String = prefs.getString(KEY_FALLBACK_MODEL, GeminiLiveModels.DEFAULT_MODEL) ?: GeminiLiveModels.DEFAULT_MODEL
    fun setFallbackModel(model: String) = prefs.edit().putString(KEY_FALLBACK_MODEL, model.ifBlank { GeminiLiveModels.DEFAULT_MODEL }).apply()

    fun getOrbScale(): Float = prefs.getFloat(KEY_ORB_SCALE, 1.0f).coerceIn(0.7f, 1.25f)
    fun setOrbScale(scale: Float) = prefs.edit().putFloat(KEY_ORB_SCALE, scale.coerceIn(0.7f, 1.25f)).apply()

    fun getOrbRotationSpeed(): Float = prefs.getFloat(KEY_ORB_ROTATION, 1.0f).coerceIn(0.5f, 2.0f)
    fun setOrbRotationSpeed(speed: Float) = prefs.edit().putFloat(KEY_ORB_ROTATION, speed.coerceIn(0.5f, 2.0f)).apply()

    fun getCustomWakeNickname(): String = prefs.getString(KEY_CUSTOM_NICKNAME, "").orEmpty()
    fun setCustomWakeNickname(nick: String) = prefs.edit().putString(KEY_CUSTOM_NICKNAME, nick.trim()).apply()

    fun isGuestMode(): Boolean = prefs.getBoolean(KEY_GUEST_MODE, false)
    fun setGuestMode(enabled: Boolean) = prefs.edit().putBoolean(KEY_GUEST_MODE, enabled).apply()

    fun isPrivacyShieldEnabled(): Boolean = prefs.getBoolean(KEY_PRIVACY_SHIELD, false)
    fun setPrivacyShieldEnabled(enabled: Boolean) = prefs.edit().putBoolean(KEY_PRIVACY_SHIELD, enabled).apply()

    fun getWakePhrases(): List<String> {
        val base = mutableListOf("hey ultron", "ok ultron", "ultron")
        val custom = getCustomWakeNickname()
        if (custom.isNotBlank()) base.add(custom.lowercase())
        return base
    }
}
