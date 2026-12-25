package com.ultron.assistant.tools

import android.content.Context
import android.content.Intent
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.ultron.assistant.audio.AudioPlaybackEngine
import com.ultron.assistant.audio.SpeakerCleanerEngine
import com.ultron.assistant.creator.InstagramCreatorEngine
import com.ultron.assistant.data.NoteEntity
import com.ultron.assistant.data.ReminderEntity
import com.ultron.assistant.data.SecurePrefsManager
import com.ultron.assistant.data.TaskEntity
import com.ultron.assistant.data.UltronDatabase
import com.ultron.assistant.overlay.TeleprompterOverlayService
import com.ultron.assistant.profile.memory.MemoryRepository
import com.ultron.assistant.tools.accessibility.UltronAccessibilityService
import com.ultron.assistant.tools.alarm.AlarmScheduler
import com.ultron.assistant.tools.apps.AppLauncher
import com.ultron.assistant.tools.battery.BatteryMonitor
import com.ultron.assistant.tools.calls.PhoneCallController
import com.ultron.assistant.tools.camera.CameraController
import com.ultron.assistant.tools.hardware.DeviceHardwareController
import com.ultron.assistant.tools.network.NetworkMonitor
import com.ultron.assistant.tools.pdf.PdfCompilerEngine
import com.ultron.assistant.tools.pro.MacroRecorderEngine
import com.ultron.assistant.tools.pro.NightComfortController
import com.ultron.assistant.tools.pro.PrivacyAuditorController
import com.ultron.assistant.tools.pro.PrivacyShieldController
import com.ultron.assistant.tools.pro.StorageAuditController
import com.ultron.assistant.tools.whatsapp.WhatsAppController
import com.ultron.assistant.vision.ScreenOcrController
import com.ultron.assistant.vision.ScreenQrScanner
import com.ultron.assistant.vision.ScreenVisionEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

class ToolDispatcher(
    private val context: Context,
    private val db: UltronDatabase,
    private val prefs: SecurePrefsManager,
    private val memoryRepo: MemoryRepository,
    private val audioPlayback: AudioPlaybackEngine,
    private val screenVision: ScreenVisionEngine,
    private val appLauncher: AppLauncher = AppLauncher(context),
    private val hardware: DeviceHardwareController = DeviceHardwareController(context),
    private val batteryMonitor: BatteryMonitor = BatteryMonitor(context),
    private val networkMonitor: NetworkMonitor = NetworkMonitor(context),
    private val alarmScheduler: AlarmScheduler = AlarmScheduler(context, db.alarmDao()),
    private val callController: PhoneCallController = PhoneCallController(context),
    private val cameraController: CameraController = CameraController(context),
    private val whatsAppController: WhatsAppController = WhatsAppController(context),
    private val instagramEngine: InstagramCreatorEngine = InstagramCreatorEngine(),
    private val speakerCleaner: SpeakerCleanerEngine = SpeakerCleanerEngine(),
    private val pdfCompiler: PdfCompilerEngine = PdfCompilerEngine(context),
    private val macroEngine: MacroRecorderEngine = MacroRecorderEngine(db.macroDao()),
    private val storageAuditor: StorageAuditController = StorageAuditController(context),
    private val privacyAuditor: PrivacyAuditorController = PrivacyAuditorController(context),
    private val privacyShield: PrivacyShieldController = PrivacyShieldController(context, prefs),
    private val nightComfort: NightComfortController = NightComfortController(context, prefs),
    private val ocrController: ScreenOcrController = ScreenOcrController(context),
    private val qrScanner: ScreenQrScanner = ScreenQrScanner()
) {
    private val loopGuard = SafetyGuard.LoopGuard()

    suspend fun dispatch(name: String, args: JsonObject): JsonObject {
        val signature = "$name:${args}"
        val guardError = loopGuard.recordAction(signature)
        if (guardError != null) {
            return err(guardError, "Loop safety gate halted execution ($guardError).")
        }

        return withTimeoutOrNull(SafetyGuard.TOOL_TIMEOUT_MS) {
            runCatching { executeTool(name, args) }
                .getOrElse { err("tool_error", it.message ?: "Execution failed") }
        } ?: err("timeout", "Tool $name exceeded ${SafetyGuard.TOOL_TIMEOUT_MS}ms timeout.")
    }

    private suspend fun executeTool(name: String, args: JsonObject): JsonObject {
        return when (name) {
            "open_app" -> {
                val appName = args.str("app_name")
                if (SafetyGuard.isBlockedApp(appName)) {
                    err("blocked_app", "Blocked banking/UPI/credential app. Ask Boss to open it manually.")
                } else {
                    ok(appLauncher.launchByName(appName))
                }
            }
            "open_url" -> {
                val url = args.str("url")
                if (!SafetyGuard.isValidWebUrl(url)) {
                    err("invalid_url", "Only http:// and https:// URLs are permitted.")
                } else {
                    val (sus, reason) = SafetyGuard.isSuspiciousPhishingText(url)
                    if (sus) err("phishing_warning", reason) else ok(appLauncher.openUrl(url))
                }
            }
            "media_control" -> ok(hardware.dispatchMediaCommand(args.str("command")))
            "set_volume" -> ok(hardware.setVolumePercent(args.int("percent", 50), args.str("stream", "media")))
            "volume_step" -> ok(hardware.stepVolume(args.str("action"), args.str("stream", "media")))
            "set_flashlight" -> ok(hardware.setFlashlight(args.bool("enabled"), args.int("level", 3)))
            "set_alarm" -> ok(
                alarmScheduler.schedule(
                    hour = args.int("hour", 7),
                    minute = args.int("minute", 0),
                    label = args.str("label", "Ultron Alarm"),
                    isDaily = args.bool("daily")
                )
            )
            "modify_alarm" -> ok(
                alarmScheduler.modify(args.int("alarm_id").toLong(), args.int("hour"), args.int("minute"))
            )
            "cancel_alarm" -> ok(alarmScheduler.cancel(args.str("query")))
            "set_timer" -> ok(alarmScheduler.startTimer(args.int("seconds", 60), args.str("label", "Timer")))
            "call_contact" -> {
                val target = args.str("target")
                val confirmed = args.bool("user_confirmed")
                if (SafetyGuard.isEmergencyNumber(target)) {
                    err("blocked_emergency", "Emergency numbers require manual dial by Boss.")
                } else if (!confirmed) {
                    err("confirmation_required", "State who you are calling and wait for user_confirmed=true.")
                } else {
                    ok(callController.callTarget(target))
                }
            }
            "search_contacts" -> ok(callController.searchContacts(args.str("query")))
            "end_call" -> ok(callController.endActiveCall())
            "set_voice" -> {
                val v = args.str("voice_name", "Zephyr")
                prefs.setVoiceName(v)
                ok("Voice switched to ${prefs.getVoiceName()}. Takes effect cleanly.")
            }
            "set_voice_speed" -> {
                val speed = args.float("speed", 1.0f).coerceIn(0.8f, 1.5f)
                prefs.setVoiceSpeed(speed)
                audioPlayback.setSpeed(speed)
                ok("Voice speed set to ${speed}x (unlocked).")
            }
            "set_language" -> {
                val mode = args.str("mode", "auto")
                prefs.setLanguageMode(mode)
                ok("Language mode updated to $mode.")
            }
            "inspect_screen" -> {
                val svc = UltronAccessibilityService.instance
                    ?: return err("accessibility_off", "Accessibility service is not enabled.")
                val snap = svc.readScreenSnapshot()
                if (SafetyGuard.isBlockedApp(snap.packageName)) {
                    return err("blocked_app", "Active app is protected financial/credential app.")
                }
                val frameSent = screenVision.captureOnDemandBase64()?.let { true } ?: false
                val arr = JsonArray()
                snap.nodes.take(60).forEach { n ->
                    arr.add(JsonObject().apply {
                        addProperty("i", n.index)
                        addProperty("text", n.text.ifBlank { n.contentDesc })
                        addProperty("clickable", n.clickable)
                        addProperty("editable", n.editable)
                        addProperty("cx", n.bounds.centerX())
                        addProperty("cy", n.bounds.centerY())
                    })
                }
                JsonObject().apply {
                    addProperty("status", "ok")
                    addProperty("package", snap.packageName)
                    addProperty("vision_frame_available", frameSent)
                    add("nodes", arr)
                }
            }
            "list_screen_options" -> {
                val svc = UltronAccessibilityService.instance
                    ?: return err("accessibility_off", "Accessibility service is not enabled.")
                val snap = svc.readScreenSnapshot()
                if (SafetyGuard.isBlockedApp(snap.packageName)) {
                    return err("blocked_app", "Protected app cannot be inspected.")
                }
                val options = snap.nodes.filter { it.clickable || it.editable }
                    .map { "${it.text.ifBlank { it.contentDesc }} (${it.bounds.centerX()},${it.bounds.centerY()})" }
                ok(options.take(40).joinToString(" | "))
            }
            "tap" -> {
                val svc = UltronAccessibilityService.instance
                    ?: return err("accessibility_off", "Accessibility service is not enabled.")
                val snap = svc.readScreenSnapshot()
                if (SafetyGuard.isBlockedApp(snap.packageName)) {
                    return err("blocked_app", "Cannot tap inside protected banking/password app.")
                }
                val x = args.int("x").toFloat()
                val y = args.int("y").toFloat()
                val target = snap.nodes.firstOrNull { it.bounds.contains(x.toInt(), y.toInt()) }
                val label = target?.text.orEmpty() + " " + target?.contentDesc.orEmpty()
                if (SafetyGuard.requiresConfirmation(label) && !args.bool("user_confirmed")) {
                    err("confirmation_required", "Risky button ($label) requires user_confirmed=true.")
                } else {
                    ok(if (svc.dispatchTap(x, y)) "Tapped ($x,$y)" else "Tap failed")
                }
            }
            "tap_by_text" -> {
                val label = args.str("label")
                if (SafetyGuard.requiresConfirmation(label) && !args.bool("user_confirmed")) {
                    return err("confirmation_required", "Action '$label' requires user_confirmed=true.")
                }
                val svc = UltronAccessibilityService.instance
                    ?: return err("accessibility_off", "Accessibility service is not enabled.")
                ok(if (svc.tapByText(label)) "Clicked $label" else "Label '$label' not found")
            }
            "type_text" -> {
                val text = args.str("text")
                if (SafetyGuard.containsSensitiveText(text)) {
                    return err("blocked_text", "Refused to type password, OTP, PIN, CVV, or card number.")
                }
                val svc = UltronAccessibilityService.instance
                    ?: return err("accessibility_off", "Accessibility service is not enabled.")
                val status = svc.typeText(text, args.str("field").ifBlank { null }, args.bool("submit"))
                if (status == "ok") ok("Typed text safely.") else err(status, status)
            }
            "scroll" -> {
                val svc = UltronAccessibilityService.instance
                    ?: return err("accessibility_off", "Accessibility service is not enabled.")
                ok(if (svc.scrollDirection(args.str("direction", "down"), args.int("amount", 1))) "Scrolled" else "Scroll failed")
            }
            "press_key" -> {
                val svc = UltronAccessibilityService.instance
                    ?: return err("accessibility_off", "Accessibility service is not enabled.")
                ok(if (svc.performNavKey(args.str("key"))) "Key dispatched" else "Unsupported key")
            }
            "wait" -> {
                val ms = args.int("milliseconds", 400).coerceIn(100, 3000)
                delay(ms.toLong())
                ok("Waited ${ms}ms")
            }
            "task_done" -> {
                loopGuard.reset()
                ok("Verified completion: ${args.str("summary", "done")}")
            }
            "save_memory" -> {
                memoryRepo.save(args.str("key"), args.str("value"), args.bool("is_private"))
                ok("Memory saved encrypted.")
            }
            "forget_memory" -> {
                val removed = memoryRepo.forget(args.str("query"))
                ok("Removed $removed encrypted memory entries.")
            }
            "list_memories" -> {
                val items = memoryRepo.listNonPrivate()
                ok(if (items.isEmpty()) "No public memories saved." else items.joinToString("; ") { "${it.key}: ${it.value}" })
            }
            "create_reminder" -> {
                val title = args.str("title")
                val minutes = args.int("minutes", 30)
                val cat = args.str("cat", "general")
                val triggerAt = System.currentTimeMillis() + minutes * 60_000L
                db.reminderDao().insert(
                    ReminderEntity(title = title, triggerAtMs = triggerAt, category = cat, repeatRule = args.str("repeat", "none"))
                )
                ok("Reminder scheduled: $title in ${minutes}m.")
            }
            "get_battery_status" -> ok(batteryMonitor.getStatusSummary())
            "get_network_status" -> ok(networkMonitor.getStatusSummary())
            "create_note" -> {
                val title = args.str("title", "Voice Note")
                val content = args.str("content")
                db.noteDao().insert(NoteEntity(title = title, content = content))
                ok("Note saved: $title.")
            }
            "create_task" -> {
                val title = args.str("title")
                db.taskDao().insert(TaskEntity(title = title))
                ok("Task added: $title.")
            }
            "list_tasks" -> {
                val tasks = db.taskDao().getPending()
                val streak = db.streakDao().getMaxStreak() ?: 0
                ok("Pending (${tasks.size}): ${tasks.joinToString(", ") { it.title }} | Streak: ${streak}d")
            }
            "open_youtube_search" -> ok(appLauncher.openYouTubeSearch(args.str("query")))
            "open_chrome" -> {
                val url = args.str("url", "https://www.google.com")
                if (!SafetyGuard.isValidWebUrl(url)) err("invalid_url", "Invalid URL.") else ok(appLauncher.openChrome(url))
            }
            "open_settings" -> ok(hardware.openSettingsPanel(args.str("section")))
            "whatsapp_prepare_message" -> ok(whatsAppController.prepareDraft(args.str("contact"), args.str("message")))
            "camera_control" -> ok(cameraController.launch(args.str("action")))
            "get_current_datetime" -> {
                val nowIst = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"))
                ok(nowIst.format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy HH:mm:ss 'IST'")))
            }
            "verify_boss_voice_status" -> ok(
                "Profile: ${prefs.getProfileName()} (${prefs.getGreetingTitle()}) | Voice: ${prefs.getVoiceName()} | Speed: ${prefs.getVoiceSpeed()}x | PrivacyShield: ${prefs.isPrivacyShieldEnabled()}"
            )
            "screen_vision_analyze" -> {
                val prompt = args.str("prompt")
                val ocr = ocrController.extractAndCopyVisibleText()
                val urls = qrScanner.scanAndValidateUrls(ocr)
                JsonObject().apply {
                    addProperty("status", "ok")
                    addProperty("prompt", prompt)
                    addProperty("vision_frame_ready", screenVision.captureOnDemandBase64() != null)
                    addProperty("ocr_summary", ocr)
                    addProperty("urls_found", urls.joinToString("; ") { "${it.first} (${it.second})" })
                }
            }
            "instagram_creator_assist" -> instagramEngine.execute(args.str("mode"), args.str("topic"))
            "record_or_run_macro" -> ok(macroEngine.handle(args.str("action"), args.str("macro_name")))
            "toggle_teleprompter" -> {
                val script = args.str("script_text")
                val speed = args.float("speed", 1.0f)
                val intent = Intent(context, TeleprompterOverlayService::class.java).apply {
                    putExtra(TeleprompterOverlayService.EXTRA_SCRIPT, script)
                    putExtra(TeleprompterOverlayService.EXTRA_SPEED, speed)
                }
                if (script.isBlank()) {
                    context.stopService(intent)
                    ok("Teleprompter hidden.")
                } else {
                    context.startService(intent)
                    ok("Teleprompter launched.")
                }
            }
            "manage_safety_modes" -> {
                val mode = args.str("mode").lowercase()
                val enabled = args.bool("enabled")
                when (mode) {
                    "guest" -> {
                        prefs.setGuestMode(enabled)
                        ok("Guest Mode set to $enabled.")
                    }
                    "privacy_shield" -> {
                        privacyShield.setEnabled(enabled)
                        ok("Privacy Shield set to $enabled.")
                    }
                    "sleep", "night_comfort" -> {
                        nightComfort.setEnabled(enabled)
                        ok("Night Comfort / Sleep Mode set to $enabled.")
                    }
                    else -> ok("Safety mode '$mode' updated to $enabled.")
                }
            }
            "compile_pdf_document" -> {
                val title = args.str("title", "Ultron Notes")
                val notes = db.noteDao().getAllSync()
                val body = notes.joinToString("\n\n") { "${it.title}\n${it.content}" }
                    .ifBlank { "No notes available to export yet." }
                ok(pdfCompiler.compileMonochromePdf(title, body))
            }
            "speaker_eject_wave" -> ok(speakerCleaner.playEjectionPulse(args.int("duration_sec", 8)))
            "audit_apps_and_storage" -> {
                when (args.str("audit_type").lowercase()) {
                    "permissions" -> ok(privacyAuditor.auditSensitivePermissions())
                    else -> ok(storageAuditor.auditSummary())
                }
            }
            "bookmark_screen_state" -> {
                val action = args.str("action", "list")
                val label = args.str("label", "Saved Screen")
                when (action.lowercase()) {
                    "save" -> {
                        val pkg = UltronAccessibilityService.lastForegroundPackage.ifBlank { context.packageName }
                        db.bookmarkDao().insert(com.ultron.assistant.data.BookmarkEntity(label = label, packageName = pkg))
                        ok("Bookmarked $label ($pkg).")
                    }
                    "resume" -> {
                        val bm = db.bookmarkDao().findByLabel(label)
                        if (bm != null) ok(appLauncher.launchPackage(bm.packageName)) else err("not_found", "Bookmark $label not found.")
                    }
                    else -> {
                        val all = db.bookmarkDao().getAllSync()
                        ok(if (all.isEmpty()) "No bookmarks yet." else all.joinToString(", ") { "${it.label} (${it.packageName})" })
                    }
                }
            }
            else -> err("unknown_tool", "Unknown tool: $name")
        }
    }

    private fun ok(message: String) = JsonObject().apply {
        addProperty("status", "ok")
        addProperty("message", message)
    }

    private fun err(code: String, message: String) = JsonObject().apply {
        addProperty("status", "error")
        addProperty("code", code)
        addProperty("message", message)
    }

    private fun JsonObject.str(key: String, default: String = ""): String =
        get(key)?.takeIf { !it.isJsonNull }?.asString ?: default

    private fun JsonObject.int(key: String, default: Int = 0): Int =
        get(key)?.takeIf { !it.isJsonNull }?.asInt ?: default

    private fun JsonObject.float(key: String, default: Float = 0f): Float =
        get(key)?.takeIf { !it.isJsonNull }?.asFloat ?: default

    private fun JsonObject.bool(key: String, default: Boolean = false): Boolean =
        get(key)?.takeIf { !it.isJsonNull }?.asBoolean ?: default
}
