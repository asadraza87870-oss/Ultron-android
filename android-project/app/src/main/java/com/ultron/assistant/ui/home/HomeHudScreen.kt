package com.ultron.assistant.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ultron.assistant.ui.orb.OrbState
import com.ultron.assistant.ui.orb.UltronFibonacciOrb
import com.ultron.assistant.ui.orb.UltronWaveformBar
import com.ultron.assistant.ui.theme.LocalUltronPalette

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeHudScreen(
    orbState: OrbState,
    audioLevel: Float,
    statusText: String,
    hasApiKey: Boolean,
    isMicActive: Boolean,
    orbScale: Float,
    orbRotationSpeed: Float,
    streakDays: Int,
    lastLatencyMs: Long,
    activeVoice: String,
    onToggleMic: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDashboard: () -> Unit,
    onOpenVisionToggle: () -> Unit,
    onDebugCycleState: () -> Unit
) {
    val palette = LocalUltronPalette.current
    var showDebugControls by remember { mutableStateOf(false) }

    val displayStatus = if (!hasApiKey) {
        "add your api key in settings"
    } else {
        statusText.lowercase()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top bar: lowercase ultron on left, plain text settings link on right (no gear icon)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ultron",
                style = MaterialTheme.typography.labelMedium,
                color = palette.foreground
            )
            Text(
                text = "settings",
                style = MaterialTheme.typography.labelMedium,
                color = palette.secondary,
                modifier = Modifier
                    .clickable(onClick = onOpenSettings)
                    .padding(vertical = 8.dp, horizontal = 4.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Exact center: 700-dot 3D Fibonacci Orb
        Box(
            modifier = Modifier.clickable(onClick = onToggleMic),
            contentAlignment = Alignment.Center
        ) {
            UltronFibonacciOrb(
                state = orbState,
                audioLevel = audioLevel,
                foregroundColor = palette.foreground,
                secondaryColor = palette.secondary,
                orbScale = orbScale,
                rotationMultiplier = orbRotationSpeed,
                size = 280.dp
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Directly below orb: crisp 28-bar monochrome audio waveform
        UltronWaveformBar(
            state = orbState,
            audioLevel = audioLevel,
            foregroundColor = palette.foreground,
            secondaryColor = palette.secondary,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // One lowercase monospace status line; long-press toggles hidden debug controls
        Text(
            text = displayStatus,
            style = MaterialTheme.typography.labelMedium,
            color = if (orbState == OrbState.STANDBY) palette.secondary else palette.foreground,
            modifier = Modifier
                .combinedClickable(
                    onClick = { if (!hasApiKey) onOpenSettings() },
                    onLongClick = { showDebugControls = !showDebugControls }
                )
                .padding(vertical = 8.dp, horizontal = 12.dp)
        )

        AnimatedVisibility(
            visible = showDebugControls,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .border(1.dp, palette.hairline)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "voice $activeVoice · ${lastLatencyMs}ms · streak ${streakDays}d",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.secondary
                )
                Text(
                    text = "cycle",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.foreground,
                    modifier = Modifier.clickable(onClick = onDebugCycleState)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        // Bottom bar: minimal mic toggle + vision + dashboard link
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isMicActive) "mic on" else "mic off",
                style = MaterialTheme.typography.labelMedium,
                color = if (isMicActive) palette.foreground else palette.secondary,
                modifier = Modifier
                    .clickable(onClick = onToggleMic)
                    .padding(vertical = 12.dp, horizontal = 4.dp)
            )
            Text(
                text = if (orbState == OrbState.VISION_ACTIVE) "vision on" else "vision",
                style = MaterialTheme.typography.labelMedium,
                color = if (orbState == OrbState.VISION_ACTIVE) palette.foreground else palette.secondary,
                modifier = Modifier
                    .clickable(onClick = onOpenVisionToggle)
                    .padding(vertical = 12.dp, horizontal = 4.dp)
            )
            Text(
                text = "dashboard",
                style = MaterialTheme.typography.labelMedium,
                color = palette.secondary,
                modifier = Modifier
                    .clickable(onClick = onOpenDashboard)
                    .padding(vertical = 12.dp, horizontal = 4.dp)
            )
        }
    }
}
