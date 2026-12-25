package com.ultron.assistant.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ultron.assistant.ui.theme.LocalUltronPalette

data class TelemetryHudState(
    val batteryPercent: Int,
    val isCharging: Boolean,
    val batteryTempC: Float,
    val chargingCurrentMa: Int,
    val networkType: String,
    val throughputKbps: Long,
    val topDataHogger: String,
    val liveVisionActive: Boolean,
    val guestModeEnabled: Boolean,
    val nightModeEnabled: Boolean,
    val teleprompterActive: Boolean,
    val macroCount: Int,
    val bookmarkCount: Int,
    val monthlyExpenseInr: Double,
    val streakDays: Int
)

@Composable
fun TelemetryHudScreen(
    state: TelemetryHudState,
    onBack: () -> Unit,
    onToggleVision: () -> Unit,
    onToggleTeleprompter: () -> Unit,
    onGenerateReelHook: () -> Unit,
    onShareApk: () -> Unit,
    onOpenAlarms: () -> Unit,
    onOpenMemory: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenSecurity: () -> Unit,
    onRunSpeakerClean: () -> Unit
) {
    val palette = LocalUltronPalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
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
                modifier = Modifier.clickable(onClick = onBack)
            )
            Text(
                text = "dashboard",
                style = MaterialTheme.typography.labelMedium,
                color = palette.foreground
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Vertical single-column monochrome wireframe panels (1px #262626)
        WireframePanel("battery & charging health") {
            PanelMetric("charge", "${state.batteryPercent}%${if (state.isCharging) " charging" else ""}")
            PanelMetric("temperature", "${state.batteryTempC} c")
            PanelMetric("current", "${state.chargingCurrentMa} ma")
        }

        Spacer(modifier = Modifier.height(12.dp))

        WireframePanel("network & data-hogger monitor") {
            PanelMetric("link", state.networkType.lowercase())
            PanelMetric("throughput", "${state.throughputKbps} kbps")
            PanelMetric("top consumer", state.topDataHogger.lowercase())
        }

        Spacer(modifier = Modifier.height(12.dp))

        WireframePanel("live screen co-pilot") {
            ActionRow(
                label = "screen vision + accessibility",
                action = if (state.liveVisionActive) "active" else "enable",
                onClick = onToggleVision
            )
            ActionRow(
                label = "guest mode / privacy shield",
                action = if (state.guestModeEnabled) "locked" else "open",
                onClick = onOpenSecurity
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        WireframePanel("instagram creator suite") {
            ActionRow("reel teleprompter overlay", if (state.teleprompterActive) "on" else "launch", onToggleTeleprompter)
            ActionRow("generate reel hooks & seo", "run", onGenerateReelHook)
        }

        Spacer(modifier = Modifier.height(12.dp))

        WireframePanel("vault, ledger & streaks") {
            PanelMetric("macros saved", "${state.macroCount}")
            PanelMetric("screen bookmarks", "${state.bookmarkCount}")
            PanelMetric("monthly hisab-kitab", "inr ${state.monthlyExpenseInr.toInt()}")
            PanelMetric("daily streak", "${state.streakDays} days")
        }

        Spacer(modifier = Modifier.height(12.dp))

        WireframePanel("modules") {
            ActionRow("alarms & reminders", "open", onOpenAlarms)
            ActionRow("encrypted memory", "open", onOpenMemory)
            ActionRow("notes & pdf vault", "open", onOpenNotes)
            ActionRow("speaker dust ejector (165hz)", "pulse", onRunSpeakerClean)
            ActionRow("share apk & setup guide", "share", onShareApk)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun WireframePanel(
    title: String,
    content: @Composable () -> Unit
) {
    val palette = LocalUltronPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, palette.hairline)
            .padding(16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = palette.secondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun PanelMetric(label: String, value: String) {
    val palette = LocalUltronPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = palette.secondary)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = palette.foreground)
    }
}

@Composable
private fun ActionRow(label: String, action: String, onClick: () -> Unit) {
    val palette = LocalUltronPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = palette.foreground)
        Text(text = action, style = MaterialTheme.typography.labelSmall, color = palette.secondary)
    }
}
