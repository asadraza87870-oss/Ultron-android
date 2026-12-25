package com.ultron.assistant.tools

// Code-enforced safety gates matching PDF Section 5B (cannot be bypassed by model prompt).
object SafetyGuard {
    const val MAX_STEP_BUDGET = 25
    const val MAX_REPEAT_COUNT = 3
    const val TOOL_TIMEOUT_MS = 5_000L

    private val blockedAppKeywords = setOf(
        // Banking & Indian UPI
        "sbi", "onlinesbi", "yono", "hdfc", "icici", "imobile", "axis", "kotak",
        "phonepe", "paytm", "gpay", "tez", "google pay", "bhim", "cred", "amazon pay",
        "mobikwik", "freecharge", "slice", "jupiter", "fi money", "bajaj finserv",
        "pnb", "bob world", "canara", "union bank", "indusind", "yes bank", "idfc",
        // Wallets, Crypto & Brokers
        "binance", "coinbase", "wazirx", "coindcx", "zerodha", "kite", "groww", "upstox",
        "angel one", "metamask", "trust wallet", "paypal", "stripe", "revolut",
        // Password Managers & Authenticators
        "bitwarden", "lastpass", "1password", "dashlane", "keepass", "enpass",
        "authy", "google authenticator", "authenticator", "microsoft authenticator",
        "nordpass", "proton pass", "duo mobile"
    )

    private val blockedPackages = setOf(
        "com.sbi.lotusintouch", "com.snapwork.hdfc", "com.csam.icici.bank.imobile",
        "com.axis.mobile", "com.msf.kbank.mobile", "com.phonepe.app", "net.one97.paytm",
        "com.google.android.apps.nbu.paisa.user", "in.org.npci.upiapp", "com.dreamplug.androidapp",
        "com.binance.dev", "com.x8bit.bitwarden", "com.lastpass.lpandroid",
        "com.onepassword.android", "com.authy.authy", "com.google.android.apps.authenticator2",
        "com.azure.authenticator", "com.zerodha.kite3", "com.nextbillion.groww"
    )

    private val riskyActionLabels = setOf(
        "send", "post", "publish", "pay", "buy", "order", "delete", "remove", "unsend",
        "transfer", "confirm payment", "place order", "submit order", "checkout", "proceed to pay"
    )

    private val emergencyNumbers = setOf("100", "101", "102", "108", "112", "911", "999", "181", "1098")

    private val phishingKeywords = listOf(
        "lottery", "won rs", "claim prize", "kyc expired", "bank account blocked",
        "urgent otp", "free recharge", "bit.ly/", "tinyurl.com/", "apk download", "click to verify"
    )

    private val sensitiveFieldRegex = Regex(
        pattern = """\b(otp|cvv|pin|password|passcode|mpin|upi\s*pin|secret\s*key|seed\s*phrase)\b""",
        option = RegexOption.IGNORE_CASE
    )

    private val candidateCardRegex = Regex("""(?<!\d)(?:\d[ -]?){13,19}(?!\d)""")

    val blockedKeywordCount: Int
        get() = blockedAppKeywords.size + blockedPackages.size

    fun isBlockedApp(nameOrPackage: String): Boolean {
        val normalized = nameOrPackage.lowercase().trim()
        if (normalized.isEmpty()) return false
        if (blockedPackages.contains(normalized)) return true
        return blockedAppKeywords.any { normalized.contains(it) }
    }

    fun isEmergencyNumber(rawNumber: String): Boolean {
        val digits = rawNumber.filter { it.isDigit() }
        return emergencyNumbers.contains(digits)
    }

    fun containsSensitiveText(text: String): Boolean {
        if (sensitiveFieldRegex.containsMatchIn(text)) return true
        return candidateCardRegex.findAll(text).any { match ->
            val digits = match.value.filter { it.isDigit() }
            digits.length in 13..19 && passesLuhnCheck(digits)
        }
    }

    fun passesLuhnCheck(digits: String): Boolean {
        if (digits.length !in 13..19 || digits.any { !it.isDigit() }) return false
        var sum = 0
        var doubleDigit = false
        for (i in digits.length - 1 downTo 0) {
            var n = digits[i] - '0'
            if (doubleDigit) {
                n *= 2
                if (n > 9) n -= 9
            }
            sum += n
            doubleDigit = !doubleDigit
        }
        return sum % 10 == 0
    }

    fun requiresConfirmation(label: String): Boolean {
        val normalized = label.lowercase().trim()
        return riskyActionLabels.any { normalized.contains(it) }
    }

    fun isSuspiciousPhishingText(text: String): Pair<Boolean, String> {
        val lower = text.lowercase()
        val hit = phishingKeywords.firstOrNull { lower.contains(it) }
        return if (hit != null) {
            true to "warning: suspicious pattern detected ($hit)"
        } else {
            false to "no obvious phishing pattern found"
        }
    }

    fun isValidWebUrl(url: String): Boolean {
        val lower = url.trim().lowercase()
        return lower.startsWith("https://") || lower.startsWith("http://")
    }

    class LoopGuard {
        private var stepCount = 0
        private var lastSignature = ""
        private var repeatCount = 0

        fun reset() {
            stepCount = 0
            lastSignature = ""
            repeatCount = 0
        }

        // Returns error code ("step_limit", "stuck") or null if safe to continue.
        fun recordAction(signature: String): String? {
            stepCount++
            if (stepCount > MAX_STEP_BUDGET) return "step_limit"
            if (signature == lastSignature) {
                repeatCount++
                if (repeatCount >= MAX_REPEAT_COUNT) return "stuck"
            } else {
                lastSignature = signature
                repeatCount = 1
            }
            return null
        }
    }
}
