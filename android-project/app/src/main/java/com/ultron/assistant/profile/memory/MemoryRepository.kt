package com.ultron.assistant.profile.memory

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class MemoryEntry(
    val key: String,
    val value: String,
    val isPrivate: Boolean = false,
    val updatedAtMs: Long = System.currentTimeMillis()
)

class MemoryRepository(context: Context) {
    private val gson = Gson()
    private val prefs: SharedPreferences

    init {
        val masterKey = MasterKey.Builder(context.applicationContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        prefs = EncryptedSharedPreferences.create(
            context.applicationContext,
            "ultron_encrypted_memory",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun save(key: String, value: String, isPrivate: Boolean = false) {
        val list = loadAll().filterNot { it.key.equals(key, ignoreCase = true) }.toMutableList()
        list.add(MemoryEntry(key = key.trim(), value = value.trim(), isPrivate = isPrivate))
        persist(list)
    }

    fun forget(query: String): Int {
        val q = query.lowercase().trim()
        val existing = loadAll()
        val remaining = existing.filterNot {
            it.key.lowercase().contains(q) || it.value.lowercase().contains(q)
        }
        persist(remaining)
        return existing.size - remaining.size
    }

    fun listNonPrivate(): List<MemoryEntry> = loadAll().filterNot { it.isPrivate }

    fun loadAll(): List<MemoryEntry> {
        val raw = prefs.getString("entries", "[]") ?: "[]"
        val type = object : TypeToken<List<MemoryEntry>>() {}.type
        return runCatching { gson.fromJson<List<MemoryEntry>>(raw, type) }.getOrNull() ?: emptyList()
    }

    private fun persist(entries: List<MemoryEntry>) {
        prefs.edit().putString("entries", gson.toJson(entries)).apply()
    }
}
