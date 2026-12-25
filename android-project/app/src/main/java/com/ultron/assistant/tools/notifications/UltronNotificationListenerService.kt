package com.ultron.assistant.tools.notifications

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.ultron.assistant.tools.SafetyGuard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class CapturedNotification(
    val packageName: String,
    val title: String,
    val body: String,
    val timestampMs: Long
)

class UltronNotificationListenerService : NotificationListenerService() {
    companion object {
        private val _recent = MutableStateFlow<List<CapturedNotification>>(emptyList())
        val recent: StateFlow<List<CapturedNotification>> = _recent

        @Volatile
        var busyModeActive: Boolean = false
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        val pkg = sbn.packageName.orEmpty()
        if (SafetyGuard.isBlockedApp(pkg)) return
        val extras = sbn.notification.extras
        val title = extras.getString("android.title").orEmpty()
        val body = extras.getCharSequence("android.text")?.toString().orEmpty()
        if (title.isBlank() && body.isBlank()) return

        val entry = CapturedNotification(pkg, title, body, System.currentTimeMillis())
        _recent.value = (listOf(entry) + _recent.value).take(40)
    }
}
