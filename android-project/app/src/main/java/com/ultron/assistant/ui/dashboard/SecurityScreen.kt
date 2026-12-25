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
import com.ultron.assistant.tools.SafetyGuard
import com.ultron.assistant.ui.theme.LocalUltronPalette

@Composable
fun SecurityScreen(
    guestModeEnabled: Boolean,
    privacyShieldEnabled: Boolean,
    sleepModeEnabled: Boolean,
    onBack: () -> Unit,
    onToggleGuestMode: () -> Unit,
    onTogglePrivacyShield: () -> Unit,
    onToggleSleepMode: () -> Unit,
    onAuditPermissions: () -> Unit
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
            modifier = Modifier.fillMaxWidth().height(44.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("back", style = MaterialTheme.typography.labelMedium, color = palette.secondary, modifier = Modifier.clickable(onClick = onBack))
            Text("security", style = MaterialTheme.typography.labelMedium, color = palette.foreground)
        }
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        ModeRow("guest / kid safe mode", guestModeEnabled, onToggleGuestMode)
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)
        ModeRow("privacy shield (lock & seal)", privacyShieldEnabled, onTogglePrivacyShield)
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)
        ModeRow("sleep / night eye-comfort mode", sleepModeEnabled, onToggleSleepMode)
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier.fillMaxWidth().border(1.dp, palette.hairline).padding(16.dp)
        ) {
            Text("code-enforced safety gates", style = MaterialTheme.typography.labelSmall, color = palette.secondary)
            Spacer(modifier = Modifier.height(10.dp))
            Text("blocked apps & keywords: ${SafetyGuard.blockedKeywordCount}", style = MaterialTheme.typography.bodyMedium, color = palette.foreground)
            Text("max automation steps: ${SafetyGuard.MAX_STEP_BUDGET}", style = MaterialTheme.typography.bodyMedium, color = palette.foreground)
            Text("stuck repeat threshold: ${SafetyGuard.MAX_REPEAT_COUNT}", style = MaterialTheme.typography.bodyMedium, color = palette.foreground)
            Text("per-tool timeout: ${SafetyGuard.TOOL_TIMEOUT_MS}ms", style = MaterialTheme.typography.bodyMedium, color = palette.foreground)
            Text("luhn 13–19 card scrubber: active", style = MaterialTheme.typography.bodyMedium, color = palette.foreground)
            Text("password/pin/otp/cvv block: active", style = MaterialTheme.typography.bodyMedium, color = palette.foreground)
            Text("user_confirmed=true gate: enforced", style = MaterialTheme.typography.bodyMedium, color = palette.foreground)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "run app privacy & permission audit",
            style = MaterialTheme.typography.labelMedium,
            color = palette.foreground,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, palette.hairline)
                .clickable(onClick = onAuditPermissions)
                .padding(16.dp)
        )
    }
}

@Composable
private fun ModeRow(label: String, enabled: Boolean, onClick: () -> Unit) {
    val palette = LocalUltronPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = palette.foreground)
        Text(
            text = if (enabled) "on" else "off",
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled) palette.foreground else palette.secondary
        )
    }
}
