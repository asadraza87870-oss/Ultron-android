package com.ultron.assistant.ui.settings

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ultron.assistant.ui.theme.LocalUltronPalette
import java.util.Locale

data class VoiceOption(
    val name: String,
    val profile: String,
    val isDefault: Boolean = false
)

val UltronVoices = listOf(
    VoiceOption("Zephyr", "bright, balanced", isDefault = true),
    VoiceOption("Kore", "warm, sharp"),
    VoiceOption("Aoede", "clear, expressive"),
    VoiceOption("Charon", "deep, calm"),
    VoiceOption("Fenrir", "bold, energetic"),
    VoiceOption("Puck", "quick, lively"),
    VoiceOption("Leda", "soft, composed"),
    VoiceOption("Orus", "firm, resonant")
)

@Composable
fun VoicePickerScreen(
    selectedVoice: String,
    voiceSpeed: Float,
    previewingVoice: String?,
    onBack: () -> Unit,
    onSelectVoice: (String) -> Unit,
    onPreviewVoice: (String) -> Unit,
    onSpeedChange: (Float) -> Unit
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
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "back",
                style = MaterialTheme.typography.labelMedium,
                color = palette.secondary,
                modifier = Modifier
                    .clickable(onClick = onBack)
                    .padding(vertical = 8.dp, horizontal = 4.dp)
            )
            Text(
                text = "voices",
                style = MaterialTheme.typography.labelMedium,
                color = palette.foreground
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            UltronVoices.forEach { voice ->
                val isSelected = selectedVoice.equals(voice.name, ignoreCase = true)
                val isPreviewing = previewingVoice.equals(voice.name, ignoreCase = true)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectVoice(voice.name) }
                        .padding(vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${voice.name.lowercase()}${if (voice.isDefault) " — default" else ""}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (isSelected) palette.foreground else palette.secondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = voice.profile,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.secondary
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isPreviewing) "playing" else "preview",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isPreviewing) palette.foreground else palette.secondary,
                            modifier = Modifier
                                .clickable { onPreviewVoice(voice.name) }
                                .padding(vertical = 6.dp, horizontal = 4.dp)
                        )
                        Text(
                            text = if (isSelected) "active" else "select",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) palette.foreground else palette.secondary
                        )
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = palette.hairline)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "speed",
                style = MaterialTheme.typography.labelMedium,
                color = palette.foreground
            )
            Text(
                text = "${String.format(Locale.US, "%.1f", voiceSpeed)}x (unlocked)",
                style = MaterialTheme.typography.labelSmall,
                color = palette.secondary
            )
        }
        Slider(
            value = voiceSpeed,
            onValueChange = { onSpeedChange(((it * 10f).toInt() / 10f).coerceIn(0.8f, 1.5f)) },
            valueRange = 0.8f..1.5f,
            colors = SliderDefaults.colors(
                thumbColor = palette.foreground,
                activeTrackColor = palette.foreground,
                inactiveTrackColor = palette.hairline
            )
        )
    }
}
