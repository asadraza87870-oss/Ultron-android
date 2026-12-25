package com.ultron.assistant.tools.hardware

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.provider.Settings
import android.view.KeyEvent

class DeviceHardwareController(private val context: Context) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

    fun setVolumePercent(percent: Int, streamName: String): String {
        val stream = mapStream(streamName)
        val max = audioManager.getStreamMaxVolume(stream)
        val target = ((percent.coerceIn(0, 100) / 100f) * max).toInt()
        audioManager.setStreamVolume(stream, target, 0)
        return "$streamName volume set to ${percent.coerceIn(0, 100)}%."
    }

    fun stepVolume(action: String, streamName: String): String {
        val stream = mapStream(streamName)
        val dir = when (action.lowercase()) {
            "up" -> AudioManager.ADJUST_RAISE
            "down" -> AudioManager.ADJUST_LOWER
            "mute" -> AudioManager.ADJUST_MUTE
            "unmute" -> AudioManager.ADJUST_UNMUTE
            else -> AudioManager.ADJUST_SAME
        }
        audioManager.adjustStreamVolume(stream, dir, 0)
        return "$streamName volume adjusted ($action)."
    }

    fun dispatchMediaCommand(command: String): String {
        val keyCode = when (command.lowercase()) {
            "play" -> KeyEvent.KEYCODE_MEDIA_PLAY
            "pause" -> KeyEvent.KEYCODE_MEDIA_PAUSE
            "next", "skip" -> KeyEvent.KEYCODE_MEDIA_NEXT
            "prev", "previous" -> KeyEvent.KEYCODE_MEDIA_PREVIOUS
            else -> KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
        }
        audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        audioManager.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        return "Media command '$command' sent."
    }

    fun setFlashlight(enabled: Boolean, level: Int = 3): String {
        val camId = cameraManager.cameraIdList.firstOrNull { id ->
            cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: return "No torch hardware found."

        return runCatching {
            val maxLevel = cameraManager.getCameraCharacteristics(camId)
                .get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1
            if (enabled && maxLevel > 1) {
                cameraManager.turnOnTorchWithStrengthLevel(camId, level.coerceIn(1, maxLevel))
            } else {
                cameraManager.setTorchMode(camId, enabled)
            }
            if (enabled) "Torch enabled (level ${level.coerceIn(1, maxLevel)}/$maxLevel)." else "Torch disabled."
        }.getOrElse { "Torch error: ${it.message}" }
    }

    fun openSettingsPanel(section: String): String {
        val action = when (section.lowercase()) {
            "wifi" -> Settings.Panel.ACTION_WIFI
            "internet", "data" -> Settings.Panel.ACTION_INTERNET_CONNECTIVITY
            "bluetooth" -> Settings.ACTION_BLUETOOTH_SETTINGS
            "hotspot" -> "android.settings.TETHER_SETTINGS"
            "battery" -> Settings.ACTION_BATTERY_SAVER_SETTINGS
            "display" -> Settings.ACTION_DISPLAY_SETTINGS
            "accessibility" -> Settings.ACTION_ACCESSIBILITY_SETTINGS
            "overlay" -> Settings.ACTION_MANAGE_OVERLAY_PERMISSION
            "usage" -> Settings.ACTION_USAGE_ACCESS_SETTINGS
            "sound", "volume" -> Settings.Panel.ACTION_VOLUME
            else -> Settings.ACTION_SETTINGS
        }
        val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            "Opened $section settings."
        }.getOrElse {
            context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            "Opened main Android settings."
        }
    }

    private fun mapStream(name: String): Int = when (name.lowercase()) {
        "alarm" -> AudioManager.STREAM_ALARM
        "ring" -> AudioManager.STREAM_RING
        "call" -> AudioManager.STREAM_VOICE_CALL
        else -> AudioManager.STREAM_MUSIC
    }
}
