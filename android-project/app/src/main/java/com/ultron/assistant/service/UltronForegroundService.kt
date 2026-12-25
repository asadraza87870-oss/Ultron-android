package com.ultron.assistant.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.ultron.assistant.MainActivity
import com.ultron.assistant.R
import com.ultron.assistant.UltronApp

class UltronForegroundService : Service() {
    companion object {
        const val CHANNEL_ID = "ultron_voice_channel"
        const val NOTIFICATION_ID = 3001
        const val ACTION_START = "com.ultron.assistant.START_SERVICE"
        const val ACTION_STOP = "com.ultron.assistant.STOP_SERVICE"
        const val ACTION_ENABLE_PROJECTION = "com.ultron.assistant.ENABLE_PROJECTION"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            (application as? UltronApp)?.sessionController?.stopSession()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val includeProjection = intent?.action == ACTION_ENABLE_PROJECTION
        val fgsType = if (includeProjection) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE or
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
        } else {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
        }

        startForeground(NOTIFICATION_ID, buildNotification(), fgsType)
        (application as? UltronApp)?.startBackgroundTriggers()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.foreground_notification_channel),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Keeps Ultron voice and screen vision responsive"
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val launchIntent = Intent(this, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(getString(R.string.foreground_notification_title))
            .setContentText(getString(R.string.foreground_notification_text))
            .setContentIntent(pending)
            .setOngoing(true)
            .build()
    }
}
