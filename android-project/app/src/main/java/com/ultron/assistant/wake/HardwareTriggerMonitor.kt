package com.ultron.assistant.wake

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

// Detects accelerometer double-shake, rear back-tap spikes, and triple-press SOS trigger.
class HardwareTriggerMonitor(
    context: Context,
    private val isShakeEnabled: () -> Boolean,
    private val isBackTapEnabled: () -> Boolean,
    private val onQuickWake: () -> Unit,
    private val onEmergencyTripleTap: () -> Unit
) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var lastShakeMs = 0L
    private var shakeCount = 0
    private var lastTapMs = 0L
    private var tapCount = 0
    private var lastPowerPressMs = 0L
    private var powerPressCount = 0

    fun start() {
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    fun registerPowerButtonPress() {
        val now = System.currentTimeMillis()
        if (now - lastPowerPressMs < 900L) {
            powerPressCount++
        } else {
            powerPressCount = 1
        }
        lastPowerPressMs = now
        if (powerPressCount == 2) {
            onQuickWake()
        } else if (powerPressCount >= 3) {
            powerPressCount = 0
            onEmergencyTripleTap()
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) return
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        val magnitude = sqrt((x * x + y * y + z * z).toDouble()).toFloat()
        val now = System.currentTimeMillis()

        // Double-shake threshold (~2.3g)
        if (isShakeEnabled() && magnitude > 22.5f) {
            if (now - lastShakeMs > 280L) {
                shakeCount = if (now - lastShakeMs < 1100L) shakeCount + 1 else 1
                lastShakeMs = now
                if (shakeCount >= 2) {
                    shakeCount = 0
                    onQuickWake()
                }
            }
        }

        // Back-tap sharp Z-axis impulse
        if (isBackTapEnabled() && kotlin.math.abs(z) > 16.5f && kotlin.math.abs(x) < 6f && kotlin.math.abs(y) < 11f) {
            if (now - lastTapMs > 180L) {
                tapCount = if (now - lastTapMs < 700L) tapCount + 1 else 1
                lastTapMs = now
                if (tapCount >= 2) {
                    tapCount = 0
                    onQuickWake()
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
