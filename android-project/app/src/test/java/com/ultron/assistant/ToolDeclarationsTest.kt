package com.ultron.assistant

import com.ultron.assistant.tools.ToolDeclarations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ToolDeclarationsTest {
    @Test
    fun declaresExactlyFiftyUniqueTools() {
        val names = ToolDeclarations.allNames()
        assertEquals(50, names.size)
        assertEquals(50, names.toSet().size)

        val json = ToolDeclarations.buildAll()
        assertEquals(50, json.size())

        val requiredProTools = listOf(
            "screen_vision_analyze",
            "instagram_creator_assist",
            "record_or_run_macro",
            "toggle_teleprompter",
            "set_voice_speed",
            "manage_safety_modes",
            "compile_pdf_document",
            "speaker_eject_wave",
            "audit_apps_and_storage",
            "bookmark_screen_state"
        )
        requiredProTools.forEach { assertTrue("Missing $it", names.contains(it)) }
    }
}
