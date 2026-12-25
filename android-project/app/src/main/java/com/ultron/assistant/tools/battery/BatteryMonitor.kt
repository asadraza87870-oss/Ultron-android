package com.ultron.assistant.tools.battery

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager

data class BatteryTelemetry(
    val percent: Int,
    val isCharging: Boolean,
    val temperatureC: Float,
    val currentMa: Int,
    val healthLabel: String
)

class BatteryMonitor(private val context: Context) {
    fun read(): BatteryTelemetry {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val temp = (intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
        val currentUa = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        val health = when (intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "degraded"
            else -> "nominal"
        }
        return BatteryTelemetry(
            percent = pct,
            isCharging = charging,
            temperatureC = temp,
            currentMa = currentUa / 1000,
            healthLabel = health
        )
    }

    fun getStatusSummary(): String {
        val t = read()
        val cable = if (t.isCharging && t.currentMa in 1..450) " (slow cable detected)" else ""
        return "Battery ${t.percent}%, ${if (t.isCharging) "charging" else "discharging"}, ${t.temperatureC}C, ${t.currentMa}mA, health ${t.healthLabel}$cable."
    }
}
