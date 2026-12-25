package com.ultron.assistant

import com.ultron.assistant.profile.PromptBuilder
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptBuilderTest {
    @Test
    fun systemPromptContainsIdentitySafetyAndInstagramRules() {
        val prompt = PromptBuilder.build(
            userName = "Asad",
            greetingTitle = "Boss",
            languageMode = "auto",
            personalityMode = "Desi Hinglish Dost",
            nowFormatted = "Thursday, 24 Dec 2026 23:00 IST"
        )
        assertTrue(prompt.contains("Asad"))
        assertTrue(prompt.contains("Boss"))
        assertTrue(prompt.contains("Hinglish"))
        assertTrue(prompt.contains("LOOK -> ACT -> CHECK"))
        assertTrue(prompt.contains("user_confirmed=true"))
        assertTrue(prompt.contains("INSTAGRAM CREATOR & GROWTH RULES"))
        assertTrue(prompt.contains("banking, UPI, wallet"))
    }
}
