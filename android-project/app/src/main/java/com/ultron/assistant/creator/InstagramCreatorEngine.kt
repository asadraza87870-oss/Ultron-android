package com.ultron.assistant.creator

import com.google.gson.JsonArray
import com.google.gson.JsonObject

// Full Instagram Growth & Creator Studio helper (features #02, #10, #18, #22, #23, #33, #39, #45, #50, #56, #62, #77).
class InstagramCreatorEngine {
    fun execute(mode: String, topic: String): JsonObject {
        val cleanTopic = topic.ifBlank { "tech tips and creator growth" }
        val result = JsonObject()
        result.addProperty("mode", mode.lowercase())
        result.addProperty("topic", cleanTopic)
        result.addProperty("requires_user_confirmation_to_post", true)

        when (mode.lowercase()) {
            "reel_hooks", "hooks" -> {
                result.add("hooks", JsonArray().apply {
                    add("Stop scrolling — this 10-second fix for $cleanTopic saves hours every week.")
                    add("Nobody talks about this hidden trick inside $cleanTopic.")
                    add("If I started $cleanTopic today from zero, here is step one.")
                })
                result.add("thumbnail_text", JsonArray().apply {
                    add("STOP DOING THIS")
                    add("3X FASTER")
                    add("REAL SECRET")
                })
            }
            "beat_sync", "cut_guide" -> {
                result.add("cut_timestamps_sec", JsonArray().apply {
                    add("0.0 - 1.5s: Bold visual hook + kinetic caption")
                    add("1.5 - 4.0s: Pattern interrupt zoom cut on beat 1")
                    add("4.0 - 9.0s: Rapid 1.2s proof clips synced to snare hits")
                    add("9.0 - 14.0s: Loopable ending pointing back to frame 1")
                })
            }
            "hashtags", "seo" -> {
                val slug = cleanTopic.lowercase().replace(Regex("[^a-z0-9]"), "")
                result.add("hashtags", JsonArray().apply {
                    add("#$slug")
                    add("#reelsindia")
                    add("#creatorgrowth")
                    add("#learnonthegram")
                    add("#dailytech")
                })
                result.addProperty("seo_caption_tip", "Place the exact keyword '$cleanTopic' inside line 1 and spoken audio in the first 3 seconds.")
            }
            "bio_audit" -> {
                result.add("checklist", JsonArray().apply {
                    add("Line 1: Who you help + exact outcome in under 7 words.")
                    add("Line 2: Proof or niche focus (daily tips / real builds).")
                    add("Line 3: Clear single CTA (comment keyword for guide).")
                    add("Highlights: Start Here, Best Reels, Results, Gear.")
                })
            }
            "series_30_day", "30_day_plan" -> {
                val days = JsonArray()
                for (d in 1..30) {
                    val pillar = when (d % 3) {
                        1 -> "Problem & Myth-Bust"
                        2 -> "Step-by-Step Mini Tutorial"
                        else -> "Real Breakdown / Case Study"
                    }
                    days.add("Day $d: $pillar — $cleanTopic")
                }
                result.add("plan", days)
            }
            "comment_reply", "dm_draft" -> {
                result.addProperty(
                    "draft_reply",
                    "Appreciate you watching! Here is the quick breakdown on $cleanTopic — let me know which step you want next."
                )
                result.addProperty("safety_note", "Draft prepared. Wait for Boss confirmation (user_confirmed=true) before sending.")
            }
            "trend_radar" -> {
                result.add("recommended_formats", JsonArray().apply {
                    add("Split-screen before/after reaction on $cleanTopic")
                    add("Pov storytelling with fast subtitle pacing")
                    add("3 mistakes beginners make in $cleanTopic")
                })
            }
            else -> {
                result.addProperty("caption", "Here is the no-fluff guide to $cleanTopic. Save this for later and comment 'GUIDE' for part two.")
                result.addProperty("pinned_comment", "Which part of $cleanTopic should I break down next?")
            }
        }
        return result
    }
}
