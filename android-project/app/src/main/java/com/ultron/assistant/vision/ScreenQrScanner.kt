package com.ultron.assistant.vision

import com.ultron.assistant.tools.SafetyGuard

// Scans extracted screen text/links for URLs and verifies phishing safety before opening.
class ScreenQrScanner {
    private val urlRegex = Regex("""https?://[^\s"'<>]+""", RegexOption.IGNORE_CASE)

    fun scanAndValidateUrls(screenText: String): List<Pair<String, String>> {
        return urlRegex.findAll(screenText)
            .map { it.value }
            .distinct()
            .map { url ->
                val (suspicious, reason) = SafetyGuard.isSuspiciousPhishingText(url)
                url to if (suspicious) reason else "safe url format"
            }
            .toList()
    }
}
