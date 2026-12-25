package com.ultron.assistant.tools.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val label = intent.getStringExtra("label") ?: "Ultron Alarm"
        val alarmId = intent.getLongExtra("alarm_id", -1L)
        val ringIntent = Intent(context, AlarmRingActivity::class.java).apply {
            putExtra("label", label)
            putExtra("alarm_id", alarmId)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        context.startActivity(ringIntent)
    }
}
