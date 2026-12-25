package com.ultron.assistant.tools.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import com.ultron.assistant.data.AlarmDao
import com.ultron.assistant.data.AlarmEntity
import java.util.Calendar
import java.util.Locale

class AlarmScheduler(
    private val context: Context,
    private val alarmDao: AlarmDao
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    suspend fun schedule(hour: Int, minute: Int, label: String, isDaily: Boolean): String {
        val h = hour.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, h)
            set(Calendar.MINUTE, m)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        val id = alarmDao.insert(
            AlarmEntity(hour = h, minute = m, label = label, isDaily = isDaily, triggerAtMs = cal.timeInMillis)
        )
        setExact(id, cal.timeInMillis, label, isDaily)
        return "Alarm #$id scheduled for ${String.format(Locale.US, "%02d:%02d", h, m)} ($label)."
    }

    suspend fun modify(alarmId: Long, hour: Int, minute: Int): String {
        val existing = alarmDao.getById(alarmId) ?: return "Alarm #$alarmId not found."
        val h = hour.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, h)
            set(Calendar.MINUTE, m)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        cancelPending(alarmId)
        alarmDao.update(existing.copy(hour = h, minute = m, triggerAtMs = cal.timeInMillis, enabled = true))
        setExact(alarmId, cal.timeInMillis, existing.label, existing.isDaily)
        return "Alarm #$alarmId moved to ${String.format(Locale.US, "%02d:%02d", h, m)}."
    }

    suspend fun cancel(query: String): String {
        val id = query.toLongOrNull()
        val match = if (id != null) {
            alarmDao.getById(id)
        } else {
            alarmDao.getAllSync().firstOrNull { it.label.contains(query, ignoreCase = true) }
        } ?: return "No alarm matching '$query' found."
        cancelPending(match.id)
        alarmDao.delete(match)
        return "Cancelled alarm #${match.id} (${match.label})."
    }

    fun startTimer(seconds: Int, label: String): String {
        val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
            putExtra(AlarmClock.EXTRA_LENGTH, seconds.coerceAtLeast(1))
            putExtra(AlarmClock.EXTRA_MESSAGE, label)
            putExtra(AlarmClock.EXTRA_SKIP_UI, true)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            "Timer started for ${seconds}s ($label)."
        }.getOrElse { "Timer fallback: ${it.message}" }
    }

    fun setExact(alarmId: Long, triggerAtMs: Long, label: String, isDaily: Boolean) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("alarm_id", alarmId)
            putExtra("label", label)
            putExtra("is_daily", isDaily)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            alarmId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
        }
    }

    private fun cancelPending(alarmId: Long) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            alarmId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
    }
}
