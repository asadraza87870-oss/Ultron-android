package com.ultron.assistant.tools.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ultron.assistant.data.UltronDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) return

        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val db = UltronDatabase.getInstance(context)
                val scheduler = AlarmScheduler(context, db.alarmDao())
                val now = System.currentTimeMillis()
                db.alarmDao().getAllSync().filter { it.enabled && it.triggerAtMs > now }.forEach { alarm ->
                    scheduler.setExact(alarm.id, alarm.triggerAtMs, alarm.label, alarm.isDaily)
                }
            }
            pending.finish()
        }
    }
}
