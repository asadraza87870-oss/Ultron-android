package com.ultron.assistant.vision

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import com.ultron.assistant.tools.SafetyGuard
import com.ultron.assistant.tools.accessibility.UltronAccessibilityService

// Copy-Anywhere OCR & screen text extractor combining Accessibility hierarchy with clipboard output.
class ScreenOcrController(private val context: Context) {
    fun extractAndCopyVisibleText(): String {
        val svc = UltronAccessibilityService.instance
            ?: return "Accessibility service is not enabled."
        val snapshot = svc.readScreenSnapshot()
        if (SafetyGuard.isBlockedApp(snapshot.packageName)) {
            return "blocked_app: Cannot extract text from protected banking or credential app."
        }
        val combined = snapshot.nodes
            .mapNotNull { it.text.takeIf { t -> t.isNotBlank() } ?: it.contentDesc.takeIf { d -> d.isNotBlank() } }
            .distinct()
            .joinToString("\n")

        if (combined.isBlank()) return "No visible text nodes found. Use screen_vision_analyze for image-based OCR."
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Ultron OCR", combined))
        return "Copied ${combined.lines().size} lines from screen to clipboard."
    }
}
