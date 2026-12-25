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
import com.ultron.assistant.profile.memory.MemoryEntry
import com.ultron.assistant.ui.theme.LocalUltronPalette

@Composable
fun MemoryScreen(
    memories: List<MemoryEntry>,
    onBack: () -> Unit,
    onForget: (String) -> Unit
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
            Text("encrypted memory", style = MaterialTheme.typography.labelMedium, color = palette.foreground)
        }
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        if (memories.isEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "aes-256 vault is empty. say remember where i kept my charger.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.secondary
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(memories, key = { it.key }) { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = item.key.lowercase(), style = MaterialTheme.typography.labelSmall, color = palette.secondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (item.isPrivate) "private entry (hidden)" else item.value,
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.foreground
                            )
                        }
                        Text(
                            text = "forget",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.secondary,
                            modifier = Modifier.clickable { onForget(item.key) }
                        )
                    }
                    HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                }
            }
        }
    }
}
