package com.ultron.assistant.tools.whatsapp

import android.content.Context
import android.content.Intent
import android.net.Uri

class WhatsAppController(private val context: Context) {
    // Always opens a pre-filled draft — never silently sends without Boss confirmation.
    fun prepareDraft(contactOrNumber: String, message: String): String {
        val digits = contactOrNumber.filter { it.isDigit() }
        val encoded = Uri.encode(message)
        val uri = if (digits.length >= 10) {
            Uri.parse("https://api.whatsapp.com/send?phone=$digits&text=$encoded")
        } else {
            Uri.parse("https://api.whatsapp.com/send?text=$encoded")
        }
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.whatsapp")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            "Prepared WhatsApp draft for $contactOrNumber. Waiting for Boss confirmation before sending."
        }.getOrElse {
            val fallback = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(fallback)
            "Opened draft link for $contactOrNumber."
        }
    }
}
