package com.ultron.assistant.tools

import com.google.gson.JsonArray
import com.google.gson.JsonObject

// Complete declarations for all 50 Gemini Live Tools (PDF Section 7: #01..#40 Base + #41..#50 v3.0 Pro).
object ToolDeclarations {
    fun emptyArray(): JsonArray = JsonArray()

    fun allNames(): List<String> = listOf(
        // Base #01-#40
        "open_app", "open_url", "media_control", "set_volume", "set_flashlight",
        "set_alarm", "set_timer", "call_contact", "set_voice", "set_language",
        "inspect_screen", "tap", "type_text", "scroll", "press_key",
        "wait", "task_done", "save_memory", "forget_memory", "list_memories",
        "create_reminder", "get_battery_status", "get_network_status", "create_note", "create_task",
        "list_tasks", "volume_step", "open_youtube_search", "open_chrome", "open_settings",
        "whatsapp_prepare_message", "search_contacts", "end_call", "camera_control", "tap_by_text",
        "list_screen_options", "modify_alarm", "cancel_alarm", "get_current_datetime", "verify_boss_voice_status",
        // New Ultron v3.0 Pro #41-#50
        "screen_vision_analyze", "instagram_creator_assist", "record_or_run_macro", "toggle_teleprompter",
        "set_voice_speed", "manage_safety_modes", "compile_pdf_document", "speaker_eject_wave",
        "audit_apps_and_storage", "bookmark_screen_state"
    )

    fun buildAll(): JsonArray = JsonArray().apply {
        add(fn("open_app", "Launch an installed Android app by name or package.", mapOf("app_name" to s("App name or package")), listOf("app_name")))
        add(fn("open_url", "Open a validated http or https URL in browser.", mapOf("url" to s("Full http/https URL")), listOf("url")))
        add(fn("media_control", "Control active media playback.", mapOf("command" to s("play, pause, next, prev, toggle")), listOf("command")))
        add(fn("set_volume", "Set audio stream volume 0-100 percent.", mapOf("percent" to i("0 to 100"), "stream" to s("media, alarm, ring, call")), listOf("percent")))
        add(fn("set_flashlight", "Toggle rear torch with Android 13+ brightness level.", mapOf("enabled" to b("true or false"), "level" to i("1 to 5")), listOf("enabled")))
        add(fn("set_alarm", "Schedule an IST alarm in Room and AlarmManager.", mapOf("hour" to i("0-23"), "minute" to i("0-59"), "label" to s("Alarm label"), "daily" to b("Repeat daily")), listOf("hour", "minute")))
        add(fn("set_timer", "Start a countdown timer via Clock intent.", mapOf("seconds" to i("Duration in seconds"), "label" to s("Timer label")), listOf("seconds")))
        add(fn("call_contact", "Search contacts and initiate confirmed call (blocks emergency numbers).", mapOf("target" to s("Contact name or number"), "user_confirmed" to b("Must be true before calling")), listOf("target")))
        add(fn("set_voice", "Switch Gemini Live voice between Zephyr and 7 others.", mapOf("voice_name" to s("Zephyr, Kore, Aoede, Charon, Fenrir, Puck, Leda, Orus")), listOf("voice_name")))
        add(fn("set_language", "Switch assistant reply language mode.", mapOf("mode" to s("auto, hinglish, hindi, english")), listOf("mode")))

        add(fn("inspect_screen", "Read active UI Accessibility hierarchy plus vision status.", emptyMap(), emptyList()))
        add(fn("tap", "Dispatch a 60ms touch gesture at screen coordinates.", mapOf("x" to i("X px"), "y" to i("Y px"), "user_confirmed" to b("Required for risky actions")), listOf("x", "y")))
        add(fn("type_text", "Type text into active input node (blocks passwords/OTPs/cards).", mapOf("text" to s("Text to type"), "field" to s("Target field hint"), "submit" to b("Press enter")), listOf("text")))
        add(fn("scroll", "Scroll the active screen smoothly.", mapOf("direction" to s("up, down, left, right"), "amount" to i("1 to 3")), listOf("direction")))
        add(fn("press_key", "Trigger global Android navigation action.", mapOf("key" to s("BACK, HOME, RECENTS, NOTIFICATIONS, QUICK_SETTINGS, SPLIT_SCREEN, LOCK_SCREEN")), listOf("key")))
        add(fn("wait", "Wait 100-3000ms for UI transitions to settle.", mapOf("milliseconds" to i("100 to 3000")), emptyList()))
        add(fn("task_done", "Record verified multi-step task completion.", mapOf("summary" to s("Verified completion summary")), emptyList()))
        add(fn("save_memory", "Store AES-256 encrypted user memory.", mapOf("key" to s("Memory key"), "value" to s("Memory value"), "is_private" to b("Hide in guest view")), listOf("key", "value")))
        add(fn("forget_memory", "Delete matching encrypted memory entries.", mapOf("query" to s("Key or keyword")), listOf("query")))
        add(fn("list_memories", "List non-secret stored memories.", emptyMap(), emptyList()))

        add(fn("create_reminder", "Schedule a timed or app-open context reminder.", mapOf("title" to s("Reminder title"), "minutes" to i("Minutes from now"), "cat" to s("Category"), "repeat" to s("none, daily, weekly")), listOf("title")))
        add(fn("get_battery_status", "Read live battery percent, temp, charging speed and health.", emptyMap(), emptyList()))
        add(fn("get_network_status", "Read Wi-Fi/5G status, throughput and top consumer.", emptyMap(), emptyList()))
        add(fn("create_note", "Save a voice or creator note in Room database.", mapOf("content" to s("Note body"), "title" to s("Note title")), listOf("content")))
        add(fn("create_task", "Add a daily to-do checklist item.", mapOf("title" to s("Task title")), listOf("title")))
        add(fn("list_tasks", "List pending tasks and daily streaks.", emptyMap(), emptyList()))
        add(fn("volume_step", "Step volume up, down, mute or unmute.", mapOf("action" to s("up, down, mute, unmute"), "stream" to s("media, alarm, ring, call")), listOf("action")))
        add(fn("open_youtube_search", "Open YouTube search for a query.", mapOf("query" to s("Search query")), listOf("query")))
        add(fn("open_chrome", "Open Chrome with a safe validated URL.", mapOf("url" to s("http/https URL")), emptyList()))
        add(fn("open_settings", "Open exact Android 13-16 Settings panel.", mapOf("section" to s("wifi, bluetooth, hotspot, battery, display, accessibility, overlay, usage, sound")), emptyList()))

        add(fn("whatsapp_prepare_message", "Prepare a safe pre-filled WhatsApp draft requiring confirmation.", mapOf("contact" to s("Phone or contact name"), "message" to s("Message text")), listOf("contact", "message")))
        add(fn("search_contacts", "Search READ_CONTACTS safely.", mapOf("query" to s("Name or partial number")), listOf("query")))
        add(fn("end_call", "End the active call when permitted.", emptyMap(), emptyList()))
        add(fn("camera_control", "Launch camera photo, video, or reel framing scanner.", mapOf("action" to s("photo, video, selfie, reel")), listOf("action")))
        add(fn("tap_by_text", "Click matching visible UI text or accessible node.", mapOf("label" to s("Button or text label")), listOf("label")))
        add(fn("list_screen_options", "List clickable buttons and editable fields on screen.", emptyMap(), emptyList()))
        add(fn("modify_alarm", "Reschedule an existing alarm by ID.", mapOf("alarm_id" to i("Alarm ID"), "hour" to i("0-23"), "minute" to i("0-59")), listOf("alarm_id", "hour", "minute")))
        add(fn("cancel_alarm", "Cancel an alarm by ID or label query.", mapOf("query" to s("ID or label")), listOf("query")))
        add(fn("get_current_datetime", "Return live IST date, weekday and time.", emptyMap(), emptyList()))
        add(fn("verify_boss_voice_status", "Return Boss Asad profile and privacy shield status.", emptyMap(), emptyList()))

        // New Ultron v3.0 Pro Tools (#41-#50)
        add(fn("screen_vision_analyze", "Analyze live screen or camera frame for Co-Pilot, OCR, QR or study help.", mapOf("prompt" to s("What to analyze on screen")), listOf("prompt")))
        add(fn("instagram_creator_assist", "Generate Reel hooks, beat-sync cuts, SEO hashtags, bio audit, 30-day plan or DM drafts.", mapOf("mode" to s("hooks, beat_sync, hashtags, bio_audit, series_30_day, comment_reply, dm_draft, trend_radar"), "topic" to s("Niche or topic")), listOf("mode")))
        add(fn("record_or_run_macro", "Record, stop, list or replay multi-step UI automation macros.", mapOf("action" to s("record, stop, run, list"), "macro_name" to s("Macro name")), listOf("action", "macro_name")))
        add(fn("toggle_teleprompter", "Show or hide floating monochrome Reel teleprompter overlay.", mapOf("script_text" to s("Script to scroll"), "speed" to n("Scroll speed 0.8 to 1.5")), emptyList()))
        add(fn("set_voice_speed", "Set unlocked playback speed from 0.8x to 1.5x (default 1.0x).", mapOf("speed" to n("0.8 to 1.5")), listOf("speed")))
        add(fn("manage_safety_modes", "Control Guest Mode, Privacy Shield, Sleep Mode or Anti-Theft Guard.", mapOf("mode" to s("guest, privacy_shield, sleep, night_comfort, find_my_phone"), "enabled" to b("true or false")), listOf("mode", "enabled")))
        add(fn("compile_pdf_document", "Export voice notes or text into a clean monochrome PDF.", mapOf("title" to s("PDF title"), "source_type" to s("notes, latest_note, diary")), listOf("title", "source_type")))
        add(fn("speaker_eject_wave", "Play a 165Hz acoustic pulse to clear water or dust from speaker.", mapOf("duration_sec" to i("2 to 30 seconds")), emptyList()))
        add(fn("audit_apps_and_storage", "Find heavy storage apps, cache hogs, or sensitive mic/camera permissions.", mapOf("audit_type" to s("storage, permissions, usage")), listOf("audit_type")))
        add(fn("bookmark_screen_state", "Save or resume exact app/article/video position.", mapOf("action" to s("save, resume, list"), "label" to s("Bookmark label")), listOf("action")))
    }

    private fun fn(
        name: String,
        description: String,
        properties: Map<String, JsonObject>,
        required: List<String>
    ): JsonObject = JsonObject().apply {
        addProperty("name", name)
        addProperty("description", description)
        add("parameters", JsonObject().apply {
            addProperty("type", "OBJECT")
            add("properties", JsonObject().apply {
                properties.forEach { (k, v) -> add(k, v) }
            })
            if (required.isNotEmpty()) {
                add("required", JsonArray().apply { required.forEach { add(it) } })
            }
        })
    }

    private fun s(desc: String) = JsonObject().apply {
        addProperty("type", "STRING")
        addProperty("description", desc)
    }

    private fun i(desc: String) = JsonObject().apply {
        addProperty("type", "INTEGER")
        addProperty("description", desc)
    }

    private fun n(desc: String) = JsonObject().apply {
        addProperty("type", "NUMBER")
        addProperty("description", desc)
    }

    private fun b(desc: String) = JsonObject().apply {
        addProperty("type", "BOOLEAN")
        addProperty("description", desc)
    }
}
