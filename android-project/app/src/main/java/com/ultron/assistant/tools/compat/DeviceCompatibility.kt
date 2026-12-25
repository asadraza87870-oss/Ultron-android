package com.ultron.assistant.tools.compat

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import com.ultron.assistant.tools.accessibility.UltronAccessibilityService

// Android 13 (API 33) through Android 16 (API 36) compatibility & Restricted Settings checklist.
object DeviceCompatibility {
    fun apiLevelSummary(): String = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"

    fun isAccessibilityEnabled(): Boolean = UltronAccessibilityService.instance != null

    fun canDrawOverlays(context: Context): Boolean = Settings.canDrawOverlays(context)

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun openRestrictedSettingsGuide(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun requestIgnoreBatteryOptimizations(context: Context) {
        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun setupChecklistLines(): List<String> = listOf(
        "1. Allow Microphone, Notifications & Unrestricted Battery.",
        "2. Android 13+: Open App Info -> three dots -> Allow restricted settings.",
        "3. Enable Ultron inside Accessibility settings for phone control.",
        "4. Grant Screen Vision (MediaProjection) only when using Live Co-Pilot.",
        "5. Paste Gemini API key in Settings and verify setupComplete OK."
    )
}
