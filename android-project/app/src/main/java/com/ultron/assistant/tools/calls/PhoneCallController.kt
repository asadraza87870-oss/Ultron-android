package com.ultron.assistant.tools.calls

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import android.telecom.TelecomManager

class PhoneCallController(private val context: Context) {
    fun searchContacts(query: String): String {
        val matches = mutableListOf<String>()
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )
        runCatching {
            context.contentResolver.query(
                uri,
                projection,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?",
                arrayOf("%$query%"),
                null
            )?.use { cursor ->
                while (cursor.moveToNext() && matches.size < 10) {
                    val name = cursor.getString(0) ?: ""
                    val number = cursor.getString(1) ?: ""
                    matches.add("$name: $number")
                }
            }
        }
        return if (matches.isEmpty()) "No contacts found matching '$query'."
        else matches.joinToString(" | ")
    }

    @SuppressLint("MissingPermission")
    fun callTarget(target: String): String {
        val number = if (target.any { it.isDigit() } && target.count { it.isDigit() } >= 6) {
            target
        } else {
            resolveFirstNumber(target) ?: return "Contact '$target' not found."
        }
        val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:${Uri.encode(number)}")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            "Calling $target."
        }.getOrElse { "Call permission missing or failed: ${it.message}" }
    }

    @Suppress("DEPRECATION")
    @SuppressLint("MissingPermission")
    fun endActiveCall(): String {
        val tm = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
        return runCatching {
            val ended = tm.endCall()
            if (ended) "Ended active call." else "No active call to end."
        }.getOrElse { "Unable to end call: ${it.message}" }
    }

    private fun resolveFirstNumber(nameQuery: String): String? {
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        return runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?",
                arrayOf("%$nameQuery%"),
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
    }
}
