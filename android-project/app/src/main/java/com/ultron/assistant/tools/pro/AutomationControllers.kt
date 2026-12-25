package com.ultron.assistant.tools.pro

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ultron.assistant.data.MacroDao
import com.ultron.assistant.data.MacroEntity
import com.ultron.assistant.tools.accessibility.UltronAccessibilityService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class MacroStep(val action: String, val x: Int, val y: Int, val text: String? = null)

class MacroRecorderEngine(private val macroDao: MacroDao) {
    private val gson = Gson()
    private var recordingName: String? = null
    private val recordedSteps = mutableListOf<MacroStep>()

    suspend fun handle(action: String, macroName: String): String {
        return when (action.lowercase()) {
            "record" -> {
                recordingName = macroName.ifBlank { "macro_${System.currentTimeMillis()}" }
                recordedSteps.clear()
                UltronAccessibilityService.onMacroEventListener = { act, x, y, txt ->
                    recordedSteps.add(MacroStep(act, x, y, txt))
                }
                "Recording macro '$recordingName'. Perform taps now, then say stop macro."
            }
            "stop" -> {
                UltronAccessibilityService.onMacroEventListener = null
                val name = recordingName ?: macroName
                if (name.isBlank() || recordedSteps.isEmpty()) {
                    "No steps recorded."
                } else {
                    macroDao.insert(MacroEntity(name = name, stepsJson = gson.toJson(recordedSteps)))
                    val count = recordedSteps.size
                    recordingName = null
                    recordedSteps.clear()
                    "Saved macro '$name' with $count steps."
                }
            }
            "run" -> {
                val entity = macroDao.findByName(macroName) ?: return "Macro '$macroName' not found."
                val type = object : TypeToken<List<MacroStep>>() {}.type
                val steps: List<MacroStep> = gson.fromJson(entity.stepsJson, type) ?: emptyList()
                val svc = UltronAccessibilityService.instance ?: return "Accessibility service is off."
                for (step in steps) {
                    if (step.action == "tap") svc.dispatchTap(step.x.toFloat(), step.y.toFloat())
                    delay(450L)
                }
                "Replayed macro '${entity.name}' (${steps.size} steps)."
            }
            else -> {
                val all = macroDao.getAllSync()
                if (all.isEmpty()) "No macros saved." else all.joinToString(", ") { it.name }
            }
        }
    }
}

class AutoScrollEngine(private val scope: CoroutineScope) {
    private var job: Job? = null

    fun start(intervalMs: Long = 3500L, direction: String = "down") {
        stop()
        job = scope.launch(Dispatchers.Main) {
            while (true) {
                UltronAccessibilityService.instance?.scrollDirection(direction, 1)
                delay(intervalMs.coerceIn(1000L, 15_000L))
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }
}

class AutoTapperEngine(private val scope: CoroutineScope) {
    private var job: Job? = null

    fun start(x: Float, y: Float, intervalMs: Long = 1000L) {
        stop()
        job = scope.launch(Dispatchers.Main) {
            while (true) {
                UltronAccessibilityService.instance?.dispatchTap(x, y)
                delay(intervalMs.coerceIn(250L, 10_000L))
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }
}

class FormAutoFillEngine {
    fun fillProfileFields(name: String, city: String, email: String, pin: String): String {
        val svc = UltronAccessibilityService.instance ?: return "Accessibility service is off."
        if (name.isNotBlank()) svc.typeText(name, "name")
        if (city.isNotBlank()) svc.typeText(city, "city")
        if (email.isNotBlank()) svc.typeText(email, "email")
        if (pin.isNotBlank() && pin.length == 6 && pin.all { it.isDigit() }) svc.typeText(pin, "pincode")
        return "Filled non-sensitive profile fields."
    }
}

class SplitScreenController {
    fun toggleSplitScreen(): String {
        val svc = UltronAccessibilityService.instance ?: return "Accessibility service is off."
        return if (svc.performNavKey("SPLIT_SCREEN")) "Split-screen toggled." else "Split-screen unsupported."
    }
}

class UsageStatsMonitor(private val context: Context) {
    fun getRecentTopAppMinutes(): List<Pair<String, Long>> {
        val mgr = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val end = System.currentTimeMillis()
        val start = end - 24L * 60L * 60L * 1000L
        return mgr.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
            .filter { it.totalTimeInForeground > 60_000L }
            .sortedByDescending { it.totalTimeInForeground }
            .take(5)
            .map { it.packageName to (it.totalTimeInForeground / 60_000L) }
    }
}

class PowerProfileController {
    fun shouldThrottleVision(batteryPercent: Int, hourOfDay: Int): Boolean {
        return batteryPercent < 15 || hourOfDay in 1..5
    }
}

class DataBridgeController(private val context: Context) {
    fun shareTextToApp(targetPackage: String?, content: String): String {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, content)
            targetPackage?.let { setPackage(it) }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(Intent.createChooser(intent, "Send via Ultron").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            "Shared content successfully."
        }.getOrElse { "Share failed: ${it.message}" }
    }
}
