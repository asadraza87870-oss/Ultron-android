package com.ultron.assistant.tools.pro

import android.app.usage.StorageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.os.storage.StorageManager
import android.provider.MediaStore
import android.provider.Settings
import android.telephony.SmsManager
import androidx.core.content.FileProvider
import com.ultron.assistant.data.SecurePrefsManager
import com.ultron.assistant.tools.accessibility.UltronAccessibilityService
import com.ultron.assistant.tools.compat.DeviceCompatibility
import com.ultron.assistant.tools.hardware.DeviceHardwareController
import com.ultron.assistant.tools.notifications.UltronNotificationListenerService
import java.io.File

class PrivacyShieldController(
    private val context: Context,
    private val prefs: SecurePrefsManager
) {
    fun setEnabled(enabled: Boolean) {
        prefs.setPrivacyShieldEnabled(enabled)
        if (enabled) {
            UltronAccessibilityService.instance?.performNavKey("LOCK_SCREEN")
        }
    }
}

class BusyModeController {
    fun setBusy(active: Boolean) {
        UltronNotificationListenerService.busyModeActive = active
    }
}

class NightComfortController(
    private val context: Context,
    private val prefs: SecurePrefsManager
) {
    fun setEnabled(enabled: Boolean) {
        prefs.setUltraDimMode(enabled)
        if (Settings.System.canWrite(context)) {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                if (enabled) 18 else 140
            )
        }
    }
}

class EmergencySosController(private val context: Context) {
    fun sendSosSms(contactNumber: String, message: String = "Emergency SOS from Asad via Ultron."): String {
        if (contactNumber.isBlank()) return "Configure an emergency contact number first."
        return runCatching {
            val sms = context.getSystemService(SmsManager::class.java)
                ?: return "SMS service unavailable on this device."
            sms.sendTextMessage(contactNumber, null, message, null, null)
            "SOS SMS dispatched to $contactNumber."
        }.getOrElse { "SOS SMS failed: ${it.message}" }
    }
}

class FindMyPhoneController(private val context: Context) {
    private val hardware = DeviceHardwareController(context)

    fun triggerLocator(): String {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val max = am.getStreamMaxVolume(AudioManager.STREAM_ALARM)
        am.setStreamVolume(AudioManager.STREAM_ALARM, max, 0)
        hardware.setFlashlight(true, 5)
        return "Find My Phone active: max alarm volume and torch enabled."
    }
}

class StorageAuditController(private val context: Context) {
    fun auditSummary(): String {
        val sm = context.getSystemService(Context.STORAGE_SERVICE) as StorageManager
        val ssm = context.getSystemService(Context.STORAGE_STATS_SERVICE) as StorageStatsManager
        return runCatching {
            val freeBytes = ssm.getFreeBytes(StorageManager.UUID_DEFAULT)
            val totalBytes = ssm.getTotalBytes(StorageManager.UUID_DEFAULT)
            val freeGb = freeBytes / (1024L * 1024L * 1024L)
            val totalGb = totalBytes / (1024L * 1024L * 1024L)
            "Storage: ${freeGb}GB free of ${totalGb}GB total (${sm.primaryStorageVolume.getDescription(context)})."
        }.getOrElse { "Storage stats unavailable." }
    }
}

class PrivacyAuditorController(private val context: Context) {
    fun auditSensitivePermissions(): String {
        val pm = context.packageManager
        val sensitive = listOf(
            "android.permission.RECORD_AUDIO",
            "android.permission.CAMERA",
            "android.permission.ACCESS_FINE_LOCATION"
        )
        val installed = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
        val hits = installed.count { pkg ->
            val requested = pkg.requestedPermissions ?: return@count false
            sensitive.any { requested.contains(it) }
        }
        return "Audited ${installed.size} visible packages; $hits request mic, camera, or precise location."
    }
}

class GallerySearchController(private val context: Context) {
    fun searchMediaByName(keyword: String): List<String> {
        val results = mutableListOf<String>()
        val uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Images.Media.DISPLAY_NAME)
        runCatching {
            context.contentResolver.query(
                uri,
                projection,
                "${MediaStore.Images.Media.DISPLAY_NAME} LIKE ?",
                arrayOf("%$keyword%"),
                "${MediaStore.Images.Media.DATE_ADDED} DESC"
            )?.use { cursor ->
                while (cursor.moveToNext() && results.size < 10) {
                    results.add(cursor.getString(0) ?: "")
                }
            }
        }
        return results
    }
}

class TransitRouteController(private val context: Context) {
    fun openMapsRoute(destination: String): String {
        val encoded = Uri.encode(destination)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$encoded")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return "Opened route to $destination."
    }
}

class ApkShareController(private val context: Context) {
    fun shareInstalledApk(): String {
        val apkSource = File(context.applicationInfo.sourceDir)
        val shareDir = File(context.cacheDir, "shares").apply { mkdirs() }
        val copy = File(shareDir, "Ultron-v3.apk")
        apkSource.copyTo(copy, overwrite = true)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", copy)
        val checklist = DeviceCompatibility.setupChecklistLines().joinToString("\n")
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.android.package-archive"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Ultron v3 Setup Guide:\n$checklist")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Share Ultron APK").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        return "Opened ShareSheet for Ultron-v3.apk + Android 13-16 checklist."
    }
}
