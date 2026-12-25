package com.ultron.assistant.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ultron.assistant.data.AlarmEntity
import com.ultron.assistant.data.ReminderEntity
import com.ultron.assistant.ui.theme.LocalUltronPalette
import java.util.Locale

@Composable
fun AlarmsRemindersScreen(
    alarms: List<AlarmEntity>,
    reminders: List<ReminderEntity>,
    onBack: () -> Unit,
    onDeleteAlarm: (AlarmEntity) -> Unit,
    onDeleteReminder: (ReminderEntity) -> Unit
) {
    val palette = LocalUltronPalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(44.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("back", style = MaterialTheme.typography.labelMedium, color = palette.secondary, modifier = Modifier.clickable(onClick = onBack))
            Text("alarms & reminders", style = MaterialTheme.typography.labelMedium, color = palette.foreground)
        }
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                Text(
                    text = "alarms (${alarms.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.secondary,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
            if (alarms.isEmpty()) {
                item {
                    Text(
                        text = "say set alarm for 6 30 am to schedule.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.secondary,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
            }
            items(alarms, key = { "alarm_${it.id}" }) { alarm ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = String.format(Locale.US, "%02d:%02d", alarm.hour, alarm.minute),
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.foreground
                        )
                        Text(
                            text = "${alarm.label.lowercase()}${if (alarm.isDaily) " · daily" else ""}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.secondary
                        )
                    }
                    Text(
                        text = "remove",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.secondary,
                        modifier = Modifier.clickable { onDeleteAlarm(alarm) }
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = palette.hairline)
            }

            item {
                Text(
                    text = "reminders (${reminders.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.secondary,
                    modifier = Modifier.padding(top = 20.dp, bottom = 12.dp)
                )
            }
            if (reminders.isEmpty()) {
                item {
                    Text(
                        text = "no pending reminders.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.secondary
                    )
                }
            }
            items(reminders, key = { "rem_${it.id}" }) { reminder ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = reminder.title, style = MaterialTheme.typography.bodyLarge, color = palette.foreground)
                        Text(
                            text = reminder.category.lowercase() + (reminder.triggerPackage?.let { " · on $it" } ?: ""),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.secondary
                        )
                    }
                    Text(
                        text = "clear",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.secondary,
                        modifier = Modifier.clickable { onDeleteReminder(reminder) }
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = palette.hairline)
            }
        }
    }
}
