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
import com.ultron.assistant.data.NoteEntity
import com.ultron.assistant.ui.theme.LocalUltronPalette

@Composable
fun NotesScreen(
    notes: List<NoteEntity>,
    onBack: () -> Unit,
    onExportPdf: (NoteEntity) -> Unit,
    onDeleteNote: (NoteEntity) -> Unit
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
            Text("notes & pdf vault", style = MaterialTheme.typography.labelMedium, color = palette.foreground)
        }
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        if (notes.isEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "offline creator idea vault is empty. dictate a note or reel script.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.secondary
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(notes, key = { it.id }) { note ->
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
                        Text(text = note.title.lowercase(), style = MaterialTheme.typography.labelMedium, color = palette.foreground)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = note.content, style = MaterialTheme.typography.bodyMedium, color = palette.secondary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                            Text(
                                text = "export pdf",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.foreground,
                                modifier = Modifier.clickable { onExportPdf(note) }
                            )
                            Text(
                                text = "delete",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.secondary,
                                modifier = Modifier.clickable { onDeleteNote(note) }
                            )
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                }
            }
        }
    }
}
