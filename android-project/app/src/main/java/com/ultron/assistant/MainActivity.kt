package com.ultron.assistant

import android.Manifest
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ultron.assistant.overlay.TeleprompterOverlayService
import com.ultron.assistant.service.UltronForegroundService
import com.ultron.assistant.tools.PermissionProxyActivity
import com.ultron.assistant.tools.battery.BatteryMonitor
import com.ultron.assistant.tools.compat.DeviceCompatibility
import com.ultron.assistant.tools.network.NetworkMonitor
import com.ultron.assistant.tools.pdf.PdfCompilerEngine
import com.ultron.assistant.tools.pro.ApkShareController
import com.ultron.assistant.tools.pro.PrivacyAuditorController
import com.ultron.assistant.ui.dashboard.AlarmsRemindersScreen
import com.ultron.assistant.ui.dashboard.MemoryScreen
import com.ultron.assistant.ui.dashboard.NotesScreen
import com.ultron.assistant.ui.dashboard.SecurityScreen
import com.ultron.assistant.ui.dashboard.TelemetryHudScreen
import com.ultron.assistant.ui.dashboard.TelemetryHudState
import com.ultron.assistant.ui.home.HomeHudScreen
import com.ultron.assistant.ui.orb.OrbState
import com.ultron.assistant.ui.settings.SettingsScreen
import com.ultron.assistant.ui.settings.SettingsUiState
import com.ultron.assistant.ui.settings.VoicePickerScreen
import com.ultron.assistant.ui.theme.UltronTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val runtimePermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        startForegroundService(Intent(this, UltronForegroundService::class.java).apply {
            action = UltronForegroundService.ACTION_START
        })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        runtimePermissions.launch(
            arrayOf(
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.POST_NOTIFICATIONS
            )
        )

        val app = application as UltronApp
        val batteryMonitor = BatteryMonitor(this)
        val networkMonitor = NetworkMonitor(this)
        val pdfCompiler = PdfCompilerEngine(this)
        val apkShare = ApkShareController(this)
        val privacyAuditor = PrivacyAuditorController(this)

        setContent {
            val scope = rememberCoroutineScope()
            var darkTheme by remember { mutableStateOf(app.prefs.isDarkTheme()) }
            var ultraDim by remember { mutableStateOf(app.prefs.isUltraDimMode()) }
            var selectedVoice by remember { mutableStateOf(app.prefs.getVoiceName()) }
            var voiceSpeed by remember { mutableFloatStateOf(app.prefs.getVoiceSpeed()) }
            var maskedKey by remember { mutableStateOf(app.prefs.getMaskedApiKey()) }
            var wakeEnabled by remember { mutableStateOf(app.prefs.isWakeWordEnabled()) }
            var shakeEnabled by remember { mutableStateOf(app.prefs.isShakeEnabled()) }
            var backTapEnabled by remember { mutableStateOf(app.prefs.isBackTapEnabled()) }
            var profileName by remember { mutableStateOf(app.prefs.getProfileName()) }
            var greetingTitle by remember { mutableStateOf(app.prefs.getGreetingTitle()) }
            var personality by remember { mutableStateOf(app.prefs.getPersonalityMode()) }
            var languageMode by remember { mutableStateOf(app.prefs.getLanguageMode()) }
            var fallbackModel by remember { mutableStateOf(app.prefs.getFallbackModel()) }
            var orbScale by remember { mutableFloatStateOf(app.prefs.getOrbScale()) }
            var orbRotation by remember { mutableFloatStateOf(app.prefs.getOrbRotationSpeed()) }
            var customNickname by remember { mutableStateOf(app.prefs.getCustomWakeNickname()) }
            var guestMode by remember { mutableStateOf(app.prefs.isGuestMode()) }
            var privacyShield by remember { mutableStateOf(app.prefs.isPrivacyShieldEnabled()) }
            var previewingVoice by remember { mutableStateOf<String?>(null) }
            var teleprompterActive by remember { mutableStateOf(false) }
            var streakDays by remember { mutableIntStateOf(0) }
            var macroCount by remember { mutableIntStateOf(0) }
            var bookmarkCount by remember { mutableIntStateOf(0) }

            val orbState by app.sessionController.orbState.collectAsState()
            val statusLine by app.sessionController.statusLine.collectAsState()
            val audioLevel by app.sessionController.audioLevel.collectAsState()
            val latencyMs by app.sessionController.lastLatencyMs.collectAsState()
            val sessionActive by app.sessionController.isSessionActive.collectAsState()
            val connectionTestStatus by app.sessionController.connectionTestResult.collectAsState()
            val visionActive by app.screenVision.isActive.collectAsState()
            val alarms by app.database.alarmDao().observeAll().collectAsState(initial = emptyList())
            val reminders by app.database.reminderDao().observeAll().collectAsState(initial = emptyList())
            val notes by app.database.noteDao().observeAll().collectAsState(initial = emptyList())
            val monthlyExpenses by app.database.expenseLedgerDao().observeTotalExpenses().collectAsState(initial = 0.0)
            var memories by remember { mutableStateOf(app.memoryRepo.loadAll()) }

            LaunchedEffect(Unit) {
                scope.launch(Dispatchers.IO) {
                    streakDays = app.database.streakDao().getMaxStreak() ?: 0
                    macroCount = app.database.macroDao().getAllSync().size
                    bookmarkCount = app.database.bookmarkDao().getAllSync().size
                }
            }

            val requestVisionConsent = {
                PermissionProxyActivity.onProjectionResult = { code, data ->
                    if (code == RESULT_OK && data != null) {
                        startForegroundService(Intent(this, UltronForegroundService::class.java).apply {
                            action = UltronForegroundService.ACTION_ENABLE_PROJECTION
                        })
                        val dm = resources.displayMetrics
                        app.screenVision.startProjection(code, data, dm.widthPixels, dm.heightPixels, dm.densityDpi)
                        app.sessionController.setVisionActive(true)
                    }
                }
                startActivity(Intent(this, PermissionProxyActivity::class.java))
            }

            UltronTheme(darkTheme = darkTheme, ultraDim = ultraDim) {
                val nav = rememberNavController()
                NavHost(
                    navController = nav,
                    startDestination = "home",
                    enterTransition = { fadeIn(tween(220)) },
                    exitTransition = { fadeOut(tween(180)) }
                ) {
                    composable("home") {
                        HomeHudScreen(
                            orbState = orbState,
                            audioLevel = audioLevel,
                            statusText = statusLine,
                            hasApiKey = maskedKey.isNotEmpty(),
                            isMicActive = sessionActive,
                            orbScale = orbScale,
                            orbRotationSpeed = orbRotation,
                            streakDays = streakDays,
                            lastLatencyMs = latencyMs,
                            activeVoice = selectedVoice.lowercase(),
                            onToggleMic = {
                                if (sessionActive) app.sessionController.stopSession()
                                else app.sessionController.startSession(enableVision = visionActive)
                            },
                            onOpenSettings = { nav.navigate("settings") },
                            onOpenDashboard = { nav.navigate("dashboard") },
                            onOpenVisionToggle = {
                                if (visionActive) {
                                    app.screenVision.stop()
                                    app.sessionController.setVisionActive(false)
                                } else {
                                    requestVisionConsent()
                                }
                            },
                            onDebugCycleState = {
                                val next = OrbState.entries[(orbState.ordinal + 1) % OrbState.entries.size]
                                app.sessionController.setVisionActive(next == OrbState.VISION_ACTIVE)
                            }
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            state = SettingsUiState(
                                maskedApiKey = maskedKey,
                                selectedVoice = selectedVoice,
                                voiceSpeed = voiceSpeed,
                                darkTheme = darkTheme,
                                wakeWordEnabled = wakeEnabled,
                                shakeTriggerEnabled = shakeEnabled,
                                backTapEnabled = backTapEnabled,
                                accessibilityEnabled = DeviceCompatibility.isAccessibilityEnabled(),
                                mediaProjectionActive = visionActive,
                                profileName = profileName,
                                greetingTitle = greetingTitle,
                                personalityMode = personality,
                                languageMode = languageMode,
                                fallbackModel = fallbackModel,
                                orbScale = orbScale,
                                orbRotationSpeed = orbRotation,
                                customWakeNickname = customNickname,
                                connectionTestStatus = connectionTestStatus
                            ),
                            onBack = { nav.popBackStack() },
                            onSaveApiKey = {
                                app.prefs.setApiKey(it)
                                maskedKey = app.prefs.getMaskedApiKey()
                            },
                            onClearApiKey = {
                                app.prefs.clearApiKey()
                                maskedKey = ""
                            },
                            onTestConnection = { app.sessionController.testApiKey(it) },
                            onOpenVoices = { nav.navigate("voices") },
                            onSpeedChange = {
                                voiceSpeed = it
                                app.prefs.setVoiceSpeed(it)
                                app.audioPlayback.setSpeed(it)
                            },
                            onToggleTheme = {
                                darkTheme = !darkTheme
                                app.prefs.setDarkTheme(darkTheme)
                            },
                            onToggleWakeWord = {
                                wakeEnabled = !wakeEnabled
                                app.prefs.setWakeWordEnabled(wakeEnabled)
                                if (wakeEnabled) app.nativeTrigger.start() else app.nativeTrigger.stop()
                            },
                            onToggleShake = {
                                shakeEnabled = !shakeEnabled
                                app.prefs.setShakeEnabled(shakeEnabled)
                            },
                            onToggleBackTap = {
                                backTapEnabled = !backTapEnabled
                                app.prefs.setBackTapEnabled(backTapEnabled)
                            },
                            onOpenAccessibilitySetup = { DeviceCompatibility.openRestrictedSettingsGuide(this@MainActivity) },
                            onOpenMediaProjectionSetup = requestVisionConsent,
                            onUpdateProfile = { name, greet ->
                                profileName = name
                                greetingTitle = greet
                                app.prefs.setProfileName(name)
                                app.prefs.setGreetingTitle(greet)
                            },
                            onCyclePersonality = {
                                val modes = listOf("Pro Tech Assistant", "Desi Hinglish Dost", "Study Coach")
                                personality = modes[(modes.indexOf(personality) + 1) % modes.size]
                                app.prefs.setPersonalityMode(personality)
                            },
                            onCycleLanguage = {
                                val langs = listOf("auto", "hinglish", "hindi", "english")
                                languageMode = langs[(langs.indexOf(languageMode) + 1) % langs.size]
                                app.prefs.setLanguageMode(languageMode)
                            },
                            onUpdateFallbackModel = {
                                fallbackModel = it
                                app.prefs.setFallbackModel(it)
                            },
                            onOrbScaleChange = {
                                orbScale = it
                                app.prefs.setOrbScale(it)
                            },
                            onOrbRotationChange = {
                                orbRotation = it
                                app.prefs.setOrbRotationSpeed(it)
                            },
                            onUpdateWakeNickname = {
                                customNickname = it
                                app.prefs.setCustomWakeNickname(it)
                            },
                            onOpenSecurity = { nav.navigate("security") }
                        )
                    }
                    composable("voices") {
                        VoicePickerScreen(
                            selectedVoice = selectedVoice,
                            voiceSpeed = voiceSpeed,
                            previewingVoice = previewingVoice,
                            onBack = { nav.popBackStack() },
                            onSelectVoice = {
                                selectedVoice = it
                                app.prefs.setVoiceName(it)
                            },
                            onPreviewVoice = {
                                previewingVoice = it
                                app.sessionController.previewVoice(it)
                            },
                            onSpeedChange = {
                                voiceSpeed = it
                                app.prefs.setVoiceSpeed(it)
                                app.audioPlayback.setSpeed(it)
                            }
                        )
                    }
                    composable("dashboard") {
                        val bat = batteryMonitor.read()
                        val net = networkMonitor.read()
                        TelemetryHudScreen(
                            state = TelemetryHudState(
                                batteryPercent = bat.percent,
                                isCharging = bat.isCharging,
                                batteryTempC = bat.temperatureC,
                                chargingCurrentMa = bat.currentMa,
                                networkType = net.linkType,
                                throughputKbps = net.downstreamKbps.toLong(),
                                topDataHogger = "rx ${net.totalRxMb}mb / tx ${net.totalTxMb}mb",
                                liveVisionActive = visionActive,
                                guestModeEnabled = guestMode,
                                nightModeEnabled = ultraDim,
                                teleprompterActive = teleprompterActive,
                                macroCount = macroCount,
                                bookmarkCount = bookmarkCount,
                                monthlyExpenseInr = monthlyExpenses,
                                streakDays = streakDays
                            ),
                            onBack = { nav.popBackStack() },
                            onToggleVision = {
                                if (visionActive) {
                                    app.screenVision.stop()
                                    app.sessionController.setVisionActive(false)
                                } else requestVisionConsent()
                            },
                            onToggleTeleprompter = {
                                teleprompterActive = !teleprompterActive
                                val intent = Intent(this@MainActivity, TeleprompterOverlayService::class.java).apply {
                                    putExtra(TeleprompterOverlayService.EXTRA_SCRIPT, "Ready Boss. Dictate your Reel script.")
                                    putExtra(TeleprompterOverlayService.EXTRA_SPEED, voiceSpeed)
                                }
                                if (teleprompterActive) startService(intent) else stopService(intent)
                            },
                            onGenerateReelHook = {
                                app.sessionController.startSession("Generate 3 high-retention Instagram Reel hooks for Boss Asad.")
                            },
                            onShareApk = { apkShare.shareInstalledApk() },
                            onOpenAlarms = { nav.navigate("alarms") },
                            onOpenMemory = {
                                memories = app.memoryRepo.loadAll()
                                nav.navigate("memory")
                            },
                            onOpenNotes = { nav.navigate("notes") },
                            onOpenSecurity = { nav.navigate("security") },
                            onRunSpeakerClean = {
                                scope.launch(Dispatchers.IO) {
                                    com.ultron.assistant.audio.SpeakerCleanerEngine().playEjectionPulse(6)
                                }
                            }
                        )
                    }
                    composable("alarms") {
                        AlarmsRemindersScreen(
                            alarms = alarms,
                            reminders = reminders,
                            onBack = { nav.popBackStack() },
                            onDeleteAlarm = { a -> scope.launch(Dispatchers.IO) { app.database.alarmDao().delete(a) } },
                            onDeleteReminder = { r -> scope.launch(Dispatchers.IO) { app.database.reminderDao().delete(r) } }
                        )
                    }
                    composable("memory") {
                        MemoryScreen(
                            memories = memories,
                            onBack = { nav.popBackStack() },
                            onForget = { key ->
                                app.memoryRepo.forget(key)
                                memories = app.memoryRepo.loadAll()
                            }
                        )
                    }
                    composable("notes") {
                        NotesScreen(
                            notes = notes,
                            onBack = { nav.popBackStack() },
                            onExportPdf = { note ->
                                scope.launch(Dispatchers.IO) { pdfCompiler.compileMonochromePdf(note.title, note.content) }
                            },
                            onDeleteNote = { note -> scope.launch(Dispatchers.IO) { app.database.noteDao().delete(note) } }
                        )
                    }
                    composable("security") {
                        SecurityScreen(
                            guestModeEnabled = guestMode,
                            privacyShieldEnabled = privacyShield,
                            sleepModeEnabled = ultraDim,
                            onBack = { nav.popBackStack() },
                            onToggleGuestMode = {
                                guestMode = !guestMode
                                app.prefs.setGuestMode(guestMode)
                            },
                            onTogglePrivacyShield = {
                                privacyShield = !privacyShield
                                app.prefs.setPrivacyShieldEnabled(privacyShield)
                            },
                            onToggleSleepMode = {
                                ultraDim = !ultraDim
                                app.prefs.setUltraDimMode(ultraDim)
                            },
                            onAuditPermissions = {
                                val report = privacyAuditor.auditSensitivePermissions()
                                app.audioPlayback.speakLocal(report)
                            }
                        )
                    }
                }
            }
        }
    }
}
