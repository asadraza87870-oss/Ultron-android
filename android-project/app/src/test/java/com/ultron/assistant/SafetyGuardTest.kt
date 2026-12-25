package com.ultron.assistant

import com.ultron.assistant.tools.SafetyGuard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SafetyGuardTest {
    @Test
    fun blocksFinancialUpiAndPasswordApps() {
        assertTrue(SafetyGuard.isBlockedApp("PhonePe"))
        assertTrue(SafetyGuard.isBlockedApp("com.sbi.lotusintouch"))
        assertTrue(SafetyGuard.isBlockedApp("HDFC MobileBanking"))
        assertTrue(SafetyGuard.isBlockedApp("Paytm"))
        assertTrue(SafetyGuard.isBlockedApp("GPay"))
        assertTrue(SafetyGuard.isBlockedApp("Bitwarden"))
        assertTrue(SafetyGuard.isBlockedApp("Google Authenticator"))
        assertTrue(SafetyGuard.isBlockedApp("Binance"))
        assertFalse(SafetyGuard.isBlockedApp("Instagram"))
        assertFalse(SafetyGuard.isBlockedApp("YouTube"))
    }

    @Test
    fun scrubsOtpPinCvvAndLuhnCards() {
        assertTrue(SafetyGuard.containsSensitiveText("My OTP is 492811"))
        assertTrue(SafetyGuard.containsSensitiveText("password123"))
        assertTrue(SafetyGuard.containsSensitiveText("CVV 982"))
        // Valid Luhn test card (4111...)
        assertTrue(SafetyGuard.passesLuhnCheck("4111111111111111"))
        assertTrue(SafetyGuard.containsSensitiveText("4111 1111 1111 1111"))
        assertFalse(SafetyGuard.passesLuhnCheck("4111111111111112"))
        assertFalse(SafetyGuard.containsSensitiveText("Meet me at 6 pm at cafe"))
    }

    @Test
    fun enforcesLoopBudgetAndStuckDetector() {
        val guard = SafetyGuard.LoopGuard()
        assertNull(guard.recordAction("tap:10,20"))
        assertNull(guard.recordAction("tap:10,20"))
        assertEquals("stuck", guard.recordAction("tap:10,20"))

        guard.reset()
        for (i in 1..SafetyGuard.MAX_STEP_BUDGET) {
            assertNull(guard.recordAction("action_$i"))
        }
        assertEquals("step_limit", guard.recordAction("action_overflow"))
    }

    @Test
    fun blocksEmergencyNumbersAndFlagsRiskyLabels() {
        assertTrue(SafetyGuard.isEmergencyNumber("112"))
        assertTrue(SafetyGuard.isEmergencyNumber("100"))
        assertFalse(SafetyGuard.isEmergencyNumber("9876543210"))
        assertTrue(SafetyGuard.requiresConfirmation("Send Message"))
        assertTrue(SafetyGuard.requiresConfirmation("Post Reel"))
        assertTrue(SafetyGuard.requiresConfirmation("Pay Now"))
        assertFalse(SafetyGuard.requiresConfirmation("Open Camera"))
    }
}
