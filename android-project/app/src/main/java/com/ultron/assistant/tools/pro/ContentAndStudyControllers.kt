package com.ultron.assistant.tools.pro

import com.ultron.assistant.audio.AudioPlaybackEngine
import com.ultron.assistant.data.SecurePrefsManager
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class DocumentNarratorEngine(private val playback: AudioPlaybackEngine) {
    fun readAloud(text: String) {
        if (text.isNotBlank()) playback.speakLocal(text)
    }

    fun stop() {
        playback.stopLocalTts()
    }
}

class VoiceNoteSummarizer {
    fun condenseToTwoLines(transcript: String): String {
        val sentences = transcript.split(Regex("[.!?]")).map { it.trim() }.filter { it.isNotBlank() }
        return if (sentences.isEmpty()) "Empty transcript."
        else sentences.take(2).joinToString(". ") + "."
    }
}

class LectureSummarizerEngine {
    fun buildTakeaways(rawNotes: String): List<String> {
        return rawNotes.split(Regex("[.!?\\n]"))
            .map { it.trim() }
            .filter { it.length > 18 }
            .take(5)
    }
}

class MorningBriefingController(private val prefs: SecurePrefsManager) {
    fun buildBriefing(batteryPct: Int, pendingTasks: Int, alarmsCount: Int): String {
        val date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMM"))
        return "Good morning ${prefs.getGreetingTitle()} ${prefs.getProfileName()}. Today is $date. " +
            "Battery is at $batteryPct percent. You have $alarmsCount active alarms and $pendingTasks pending tasks."
    }
}

class TonePolisherController {
    fun polishDraft(raw: String, professional: Boolean = true): String {
        val trimmed = raw.trim().replace(Regex("\\s+"), " ")
        if (trimmed.isBlank()) return raw
        val capitalized = trimmed.replaceFirstChar { it.uppercase() }
        return if (professional && !capitalized.endsWith(".")) "$capitalized." else capitalized
    }
}

class UserRosterManager(private val prefs: SecurePrefsManager) {
    fun switchUser(name: String, greeting: String) {
        prefs.setProfileName(name)
        prefs.setGreetingTitle(greeting)
    }

    fun currentLabel(): String = "${prefs.getProfileName()} (${prefs.getGreetingTitle()})"
}
