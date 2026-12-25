package com.ultron.assistant.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.unit.dp
import com.ultron.assistant.ui.theme.LocalUltronPalette
import java.util.Locale

data class SettingsUiState(
    val maskedApiKey: String,
    val selectedVoice: String,
    val voiceSpeed: Float,
    val darkTheme: Boolean,
    val wakeWordEnabled: Boolean,
    val shakeTriggerEnabled: Boolean,
    val backTapEnabled: Boolean,
    val accessibilityEnabled: Boolean,
    val mediaProjectionActive: Boolean,
    val profileName: String,
    val greetingTitle: String,
    val personalityMode: String,
    val languageMode: String,
    val fallbackModel: String,
    val orbScale: Float,
    val orbRotationSpeed: Float,
    val customWakeNickname: String,
    val connectionTestStatus: String
)

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onBack: () -> Unit,
    onSaveApiKey: (String) -> Unit,
    onClearApiKey: () -> Unit,
    onTestConnection: (String) -> Unit,
    onOpenVoices: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onToggleTheme: () -> Unit,
    onToggleWakeWord: () -> Unit,
    onToggleShake: () -> Unit,
    onToggleBackTap: () -> Unit,
    onOpenAccessibilitySetup: () -> Unit,
    onOpenMediaProjectionSetup: () -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onCyclePersonality: () -> Unit,
    onCycleLanguage: () -> Unit,
    onUpdateFallbackModel: (String) -> Unit,
    onOrbScaleChange: (Float) -> Unit,
    onOrbRotationChange: (Float) -> Unit,
    onUpdateWakeNickname: (String) -> Unit,
    onOpenSecurity: () -> Unit
) {
    val palette = LocalUltronPalette.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    var showApiKeyEditor by remember { mutableStateOf(false) }
    var apiKeyDraft by remember { mutableStateOf("") }
    var showProfileEditor by remember { mutableStateOf(false) }
    var nameDraft by remember { mutableStateOf(state.profileName) }
    var greetingDraft by remember { mutableStateOf(state.greetingTitle) }
    var nicknameDraft by remember { mutableStateOf(state.customWakeNickname) }
    var showAdvanced by remember { mutableStateOf(false) }
    var modelDraft by remember { mutableStateOf(state.fallbackModel) }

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
                modifier = Modifier
                    .clickable(onClick = onBack)
                    .padding(vertical = 8.dp, horizontal = 4.dp)
            )
            Text(
                text = "settings",
                style = MaterialTheme.typography.labelMedium,
                color = palette.foreground
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        // 1. API Key
        SettingsRow(
            label = "api key",
            value = state.maskedApiKey.ifEmpty { "not set" },
            onClick = { showApiKeyEditor = !showApiKeyEditor }
        )
        AnimatedVisibility(visible = showApiKeyEditor, enter = fadeIn(), exit = fadeOut()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .border(1.dp, palette.hairline)
                    .padding(14.dp)
            ) {
                BasicTextField(
                    value = apiKeyDraft,
                    onValueChange = { apiKeyDraft = it.trim() },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.foreground),
                    cursorBrush = SolidColor(palette.foreground),
                    decorationBox = { inner ->
                        if (apiKeyDraft.isEmpty()) {
                            Text(
                                text = "paste gemini api key",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.secondary
                            )
                        }
                        inner()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, palette.hairline)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "paste",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.foreground,
                        modifier = Modifier.clickable {
                            clipboard.getText()?.text?.trim()?.let { apiKeyDraft = it }
                        }
                    )
                    Text(
                        text = "clear",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.secondary,
                        modifier = Modifier.clickable {
                            apiKeyDraft = ""
                            onClearApiKey()
                        }
                    )
                    Text(
                        text = "test",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.foreground,
                        modifier = Modifier.clickable {
                            onTestConnection(apiKeyDraft)
                        }
                    )
                    Text(
                        text = "cancel",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.secondary,
                        modifier = Modifier.clickable {
                            apiKeyDraft = ""
                            showApiKeyEditor = false
                        }
                    )
                    Text(
                        text = "save",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.foreground,
                        modifier = Modifier.clickable {
                            if (apiKeyDraft.isNotBlank()) {
                                onSaveApiKey(apiKeyDraft)
                                apiKeyDraft = ""
                                showApiKeyEditor = false
                            }
                        }
                    )
                }
                if (state.connectionTestStatus.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = state.connectionTestStatus.lowercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.secondary
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        // 2. Voice — Zephyr default
        SettingsRow(
            label = "voice",
            value = "${state.selectedVoice.lowercase()}${if (state.selectedVoice.equals("Zephyr", true)) " (default)" else ""}",
            onClick = onOpenVoices
        )
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        // 3. Speed — 1.0x UNLOCKED (0.8x to 1.5x)
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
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
                    text = "${String.format(Locale.US, "%.1f", state.voiceSpeed)}x (unlocked)",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.secondary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Slider(
                value = state.voiceSpeed,
                onValueChange = { onSpeedChange(((it * 10f).toInt() / 10f).coerceIn(0.8f, 1.5f)) },
                valueRange = 0.8f..1.5f,
                colors = SliderDefaults.colors(
                    thumbColor = palette.foreground,
                    activeTrackColor = palette.foreground,
                    inactiveTrackColor = palette.hairline
                )
            )
        }
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        // 4. Wake word & hardware triggers
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
            Text(
                text = "wake word & triggers",
                style = MaterialTheme.typography.labelMedium,
                color = palette.foreground
            )
            Spacer(modifier = Modifier.height(10.dp))
            ToggleLine("voice trigger (hey ultron)", state.wakeWordEnabled, onToggleWakeWord)
            ToggleLine("double-shake trigger", state.shakeTriggerEnabled, onToggleShake)
            ToggleLine("back-tap trigger", state.backTapEnabled, onToggleBackTap)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = nicknameDraft,
                    onValueChange = { nicknameDraft = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.foreground),
                    cursorBrush = SolidColor(palette.foreground),
                    decorationBox = { inner ->
                        if (nicknameDraft.isEmpty()) {
                            Text("custom nickname", style = MaterialTheme.typography.bodyMedium, color = palette.secondary)
                        }
                        inner()
                    },
                    modifier = Modifier.weight(1f).padding(end = 12.dp)
                )
                Text(
                    text = "apply",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.foreground,
                    modifier = Modifier.clickable { onUpdateWakeNickname(nicknameDraft.trim()) }
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        // 5. Theme — black / white instant inverse flip
        SettingsRow(
            label = "theme",
            value = if (state.darkTheme) "black" else "white",
            onClick = onToggleTheme
        )
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        // 6. Phone control & screen vision + Android 13-16 Restricted Settings Guide
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
            Text(
                text = "phone control & screen vision",
                style = MaterialTheme.typography.labelMedium,
                color = palette.foreground
            )
            Spacer(modifier = Modifier.height(10.dp))
            ToggleLine("accessibility service", state.accessibilityEnabled, onOpenAccessibilitySetup)
            ToggleLine("mediaprojection vision", state.mediaProjectionActive, onOpenMediaProjectionSetup)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "android 13–16 setup: app info -> three dots -> allow restricted settings -> enable ultron in accessibility.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.secondary
            )
        }
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        // 7. User profile — Asad (Boss)
        SettingsRow(
            label = "user profile",
            value = "${state.profileName} (${state.greetingTitle})",
            onClick = { showProfileEditor = !showProfileEditor }
        )
        AnimatedVisibility(visible = showProfileEditor, enter = fadeIn(), exit = fadeOut()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .border(1.dp, palette.hairline)
                    .padding(14.dp)
            ) {
                BasicTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.foreground),
                    cursorBrush = SolidColor(palette.foreground),
                    modifier = Modifier.fillMaxWidth().border(1.dp, palette.hairline).padding(10.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                BasicTextField(
                    value = greetingDraft,
                    onValueChange = { greetingDraft = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.foreground),
                    cursorBrush = SolidColor(palette.foreground),
                    modifier = Modifier.fillMaxWidth().border(1.dp, palette.hairline).padding(10.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "save profile",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.foreground,
                    modifier = Modifier.clickable {
                        onUpdateProfile(nameDraft.ifBlank { "Asad" }, greetingDraft.ifBlank { "Boss" })
                        showProfileEditor = false
                    }
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        SettingsRow("personality", state.personalityMode.lowercase(), onCyclePersonality)
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)
        SettingsRow("language", state.languageMode.lowercase(), onCycleLanguage)
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)
        SettingsRow("security & safety guard", "inspect", onOpenSecurity)
        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        SettingsRow("advanced", if (showAdvanced) "hide" else "show") {
            showAdvanced = !showAdvanced
        }
        AnimatedVisibility(visible = showAdvanced, enter = fadeIn(), exit = fadeOut()) {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                Text("fallback live model", style = MaterialTheme.typography.labelSmall, color = palette.secondary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicTextField(
                        value = modelDraft,
                        onValueChange = { modelDraft = it.trim() },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.foreground),
                        cursorBrush = SolidColor(palette.foreground),
                        modifier = Modifier.weight(1f).border(1.dp, palette.hairline).padding(10.dp)
                    )
                    Spacer(modifier = Modifier.padding(4.dp))
                    Text(
                        text = "save",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.foreground,
                        modifier = Modifier.clickable { onUpdateFallbackModel(modelDraft) }
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "orb scale ${String.format(Locale.US, "%.2f", state.orbScale)}x",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.secondary
                )
                Slider(
                    value = state.orbScale,
                    onValueChange = onOrbScaleChange,
                    valueRange = 0.7f..1.25f,
                    colors = SliderDefaults.colors(
                        thumbColor = palette.foreground,
                        activeTrackColor = palette.foreground,
                        inactiveTrackColor = palette.hairline
                    )
                )
                Text(
                    text = "orb rotation ${String.format(Locale.US, "%.2f", state.orbRotationSpeed)}x",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.secondary
                )
                Slider(
                    value = state.orbRotationSpeed,
                    onValueChange = onOrbRotationChange,
                    valueRange = 0.5f..2.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = palette.foreground,
                        activeTrackColor = palette.foreground,
                        inactiveTrackColor = palette.hairline
                    )
                )
            }
        }
    }
}

@Composable
private fun SettingsRow(label: String, value: String, onClick: () -> Unit) {
    val palette = LocalUltronPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = palette.foreground)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = palette.secondary)
    }
}

@Composable
private fun ToggleLine(label: String, enabled: Boolean, onClick: () -> Unit) {
    val palette = LocalUltronPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = palette.foreground)
        Text(
            text = if (enabled) "on" else "off",
            style = MaterialTheme.typography.labelSmall,
            color = if (enabled) palette.foreground else palette.secondary
        )
    }
}
