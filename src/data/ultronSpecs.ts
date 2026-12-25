export interface VoiceSpec {
  name: string;
  profile: string;
  isDefault?: boolean;
  pitch: number;
  rateOffset: number;
}

export const ULTRON_VOICES: VoiceSpec[] = [
  { name: 'Zephyr', profile: 'bright, balanced', isDefault: true, pitch: 1.0, rateOffset: 0.0 },
  { name: 'Kore', profile: 'warm, sharp', pitch: 1.08, rateOffset: 0.02 },
  { name: 'Aoede', profile: 'clear, expressive', pitch: 1.12, rateOffset: 0.0 },
  { name: 'Charon', profile: 'deep, calm', pitch: 0.78, rateOffset: -0.04 },
  { name: 'Fenrir', profile: 'bold, energetic', pitch: 0.88, rateOffset: 0.06 },
  { name: 'Puck', profile: 'quick, lively', pitch: 1.06, rateOffset: 0.09 },
  { name: 'Leda', profile: 'soft, composed', pitch: 1.04, rateOffset: -0.03 },
  { name: 'Orus', profile: 'firm, resonant', pitch: 0.82, rateOffset: -0.01 },
];

export interface ProFeatureSpec {
  id: number;
  name: string;
  kotlinRef: string;
  fileMatch: string;
  behavior: string;
  group: 'core' | 'creator' | 'vision' | 'device' | 'safety' | 'study';
}

export const ALL_90_FEATURES: ProFeatureSpec[] = [
  { id: 1, name: 'Live Screen Co-Pilot & Continuous Vision', kotlinRef: 'ScreenVisionEngine.kt + UltronAccessibilityService.kt', fileMatch: 'ScreenVisionEngine.kt', behavior: 'Combines Accessibility node snapshots with MediaProjection frames so Ultron sees active UI and guides/executes taps.', group: 'vision' },
  { id: 2, name: 'Instagram Growth & Creator Studio', kotlinRef: 'InstagramCreatorEngine.kt + PromptBuilder.kt', fileMatch: 'InstagramCreatorEngine.kt', behavior: 'Generates Reel hooks, captions, SEO hashtags, and assists with confirmed DM/comment workflows.', group: 'creator' },
  { id: 3, name: 'Zero Extra Engine Mode (Ultra-Fast Native)', kotlinRef: 'NativeSpeechTrigger.kt + AudioPlaybackEngine.kt', fileMatch: 'NativeSpeechTrigger.kt', behavior: 'Uses built-in Android SpeechRecognizer, TextToSpeech, and direct Gemini Live WebSocket with zero bundled Vosk bloat.', group: 'core' },
  { id: 4, name: 'Shake & Power-Button Quick Trigger', kotlinRef: 'HardwareTriggerMonitor.kt + SensorManager', fileMatch: 'HardwareTriggerMonitor.kt', behavior: 'Detects accelerometer double-shake or power-button combo to wake LiveVoiceSession immediately.', group: 'core' },
  { id: 5, name: 'Voice-to-App Workflow Recorder', kotlinRef: 'AutomationControllers.kt + MacroDao', fileMatch: 'AutomationControllers.kt', behavior: 'Records tap/scroll/type sequences once and replays them on a single voice command.', group: 'core' },
  { id: 6, name: 'Floating Monochrome Reel Teleprompter', kotlinRef: 'TeleprompterOverlayService.kt', fileMatch: 'TeleprompterOverlayService.kt', behavior: 'Displays a pure black/white scrolling script overlay over camera/Instagram while recording Reels.', group: 'creator' },
  { id: 7, name: 'Instant Screen Translator & Study Helper', kotlinRef: 'ScreenVisionEngine.kt + screen_vision_analyze', fileMatch: 'ScreenVisionEngine.kt', behavior: 'Reads on-screen English/Urdu/technical text and explains it in simple Hindi/Hinglish without copy-paste.', group: 'study' },
  { id: 8, name: 'Smart Call & Message Co-Pilot', kotlinRef: 'CallNotificationCoPilot.kt + UltronNotificationListenerService', fileMatch: 'CallNotificationCoPilot.kt', behavior: 'Summarizes incoming calls/messages and drafts context-aware replies when Boss is busy.', group: 'device' },
  { id: 9, name: 'Battery-Saver Whisper & Sleep Mode', kotlinRef: 'BatteryMonitor.kt + PowerProfileController', fileMatch: 'BatteryMonitor.kt', behavior: 'Automatically throttles screen vision below 15% battery or during scheduled night hours.', group: 'device' },
  { id: 10, name: 'Instagram Comment & DM Auto-Engager', kotlinRef: 'InstagramCreatorEngine.kt + SafetyGuard.kt', fileMatch: 'InstagramCreatorEngine.kt', behavior: 'Drafts authentic replies to post comments and DMs with mandatory user_confirmed=true gate.', group: 'creator' },
  { id: 11, name: 'Camera Reel Idea & Pose Scanner', kotlinRef: 'CameraController.kt + screen_vision_analyze', fileMatch: 'CameraController.kt', behavior: 'Analyzes camera preview framing to suggest trending Reel angles, poses, and audio concepts.', group: 'creator' },
  { id: 12, name: 'Smart Screen-Lock & Privacy Shield', kotlinRef: 'PrivacyShieldController + AccessibilityService', fileMatch: 'SafetyAndDeviceControllers.kt', behavior: 'Locks screen, hides floating orb, and seals encrypted memory instantly on "Ultron, lock down".', group: 'safety' },
  { id: 13, name: 'Auto-Fill Forms & Address Assistant', kotlinRef: 'FormAutoFillEngine + UltronAccessibilityService', fileMatch: 'AutomationControllers.kt', behavior: 'Fills non-sensitive profile fields (name Asad, city, email, pin) into active form inputs.', group: 'core' },
  { id: 14, name: 'Offline Quick-Dial & Emergency SOS', kotlinRef: 'EmergencySosController + SmsManager', fileMatch: 'SafetyAndDeviceControllers.kt', behavior: 'Triggers trusted contact call and GPS location SMS offline via voice or triple-press.', group: 'safety' },
  { id: 15, name: 'Custom Voice Personality Modes', kotlinRef: 'PromptBuilder.kt + SecurePrefsManager.kt', fileMatch: 'PromptBuilder.kt', behavior: 'Switches assistant tone between Desi Hinglish Dost, Pro Tech Assistant, and Study Coach.', group: 'core' },
  { id: 16, name: 'Hands-Free Auto-Scroll Reading Mode', kotlinRef: 'AutoScrollEngine + UltronAccessibilityService', fileMatch: 'AutomationControllers.kt', behavior: 'Dispatches periodic scroll gestures for Reels, Shorts, or long articles.', group: 'vision' },
  { id: 17, name: 'Voice Daily Hisab-Kitab Tracker', kotlinRef: 'ExpenseLedgerDao + UltronDatabase.kt', fileMatch: 'UltronDatabase.kt', behavior: 'Logs daily expenses/savings locally by voice in Room DB and computes monthly totals.', group: 'device' },
  { id: 18, name: 'Instagram Viral Trend & Audio Radar', kotlinRef: 'InstagramCreatorEngine.kt + screen_vision_analyze', fileMatch: 'InstagramCreatorEngine.kt', behavior: 'Scans visible Instagram feed trends to recommend high-reach topics in your niche.', group: 'creator' },
  { id: 19, name: 'Spam Call Blocker & AI Gatekeeper', kotlinRef: 'UltronCallScreeningService.kt', fileMatch: 'UltronCallScreeningService.kt', behavior: 'Flags unknown/spam callers on screen and offers silence/decline control.', group: 'safety' },
  { id: 20, name: 'Voice Gallery Photo & Note Finder', kotlinRef: 'GallerySearchController + ContentResolver', fileMatch: 'SafetyAndDeviceControllers.kt', behavior: 'Queries MediaStore.Images/Video by date, folder, or keyword on voice request.', group: 'device' },
  { id: 21, name: 'Back-Tap & Custom Nickname Trigger', kotlinRef: 'HardwareTriggerMonitor.kt + NativeSpeechTrigger.kt', fileMatch: 'HardwareTriggerMonitor.kt', behavior: 'Supports custom wake nicknames and accelerometer back-tap activation.', group: 'core' },
  { id: 22, name: 'Instagram Profile & Bio Audit', kotlinRef: 'InstagramCreatorEngine.kt + screen_vision_analyze', fileMatch: 'InstagramCreatorEngine.kt', behavior: 'Reviews visible profile bio, highlights, and grid layout to suggest conversion improvements.', group: 'creator' },
  { id: 23, name: 'Story & Status Caption Maker', kotlinRef: 'InstagramCreatorEngine.kt', fileMatch: 'InstagramCreatorEngine.kt', behavior: 'Generates Hindi/English captions for WhatsApp Status and Instagram Stories.', group: 'creator' },
  { id: 24, name: 'Voice Wi-Fi, Hotspot & Data Controller', kotlinRef: 'DeviceHardwareController.kt + NetworkMonitor.kt', fileMatch: 'DeviceHardwareController.kt', behavior: 'Opens exact Android 13-16 connectivity panels and reports live data usage.', group: 'device' },
  { id: 25, name: 'Visual Memory Assistant (Where Did I Keep It?)', kotlinRef: 'MemoryRepository.kt + save_memory', fileMatch: 'MemoryRepository.kt', behavior: 'Stores item locations (keys, charger, documents) in AES-256 memory and recalls them instantly.', group: 'core' },
  { id: 26, name: 'Focus & Screen-Time Detox Guard', kotlinRef: 'UsageStatsMonitor + UsageStatsManager', fileMatch: 'AutomationControllers.kt', behavior: 'Alerts Boss after prolonged Reels/gaming sessions and exits distracting apps on command.', group: 'study' },
  { id: 27, name: 'Live Screen-Share Buddy', kotlinRef: 'ScreenVisionEngine.kt + GeminiSessionController.kt', fileMatch: 'GeminiSessionController.kt', behavior: 'Continuous conversational screen walkthrough for settings, troubleshooting, and learning.', group: 'vision' },
  { id: 28, name: 'Instagram Best-Time-to-Post Reminder', kotlinRef: 'AlarmScheduler.kt + ReminderDao', fileMatch: 'AlarmScheduler.kt', behavior: 'Schedules reminders aligned with peak follower engagement windows.', group: 'creator' },
  { id: 29, name: 'Voice-to-Notes & Monochrome PDF Formatter', kotlinRef: 'PdfCompilerEngine.kt + PdfDocument', fileMatch: 'PdfCompilerEngine.kt', behavior: 'Converts spoken notes/essays into structured headings and clean monochrome PDFs.', group: 'study' },
  { id: 30, name: 'Driving / Sleeping Auto-Busy Mode', kotlinRef: 'BusyModeController + UltronNotificationListenerService', fileMatch: 'SafetyAndDeviceControllers.kt', behavior: 'Auto-handles routine alerts and drafts polite busy replies while driving or sleeping.', group: 'safety' },
  { id: 31, name: 'Voice Storage Cleaner & Heavy App Finder', kotlinRef: 'StorageAuditController + StorageStatsManager', fileMatch: 'SafetyAndDeviceControllers.kt', behavior: 'Identifies large unused files, cache hogs, and heavy apps via voice.', group: 'device' },
  { id: 32, name: 'One-Command Deep App Shortcuts', kotlinRef: 'AppLauncher.kt + Intent', fileMatch: 'AppLauncher.kt', behavior: 'Launches deep intents directly (Instagram Reel camera, YouTube search, WhatsApp draft).', group: 'core' },
  { id: 33, name: 'Instagram Reel Hook & Thumbnail Tester', kotlinRef: 'InstagramCreatorEngine.kt + instagram_creator_assist', fileMatch: 'InstagramCreatorEngine.kt', behavior: 'Generates 3 high-retention opening hooks and bold thumbnail text variations.', group: 'creator' },
  { id: 34, name: 'Copy-Anywhere Screen OCR Tool', kotlinRef: 'ScreenOcrController.kt + UltronAccessibilityService.kt', fileMatch: 'ScreenOcrController.kt', behavior: 'Extracts uncopyable text from images, captions, and comments to clipboard.', group: 'vision' },
  { id: 35, name: 'Daily Morning Briefing & Weather Digest', kotlinRef: 'MorningBriefingController + PromptBuilder.kt', fileMatch: 'ContentAndStudyControllers.kt', behavior: 'Delivers a crisp 30-second morning digest of date, battery, alarms, and pending tasks.', group: 'core' },
  { id: 36, name: 'Voice Split-Screen Multitasking Manager', kotlinRef: 'SplitScreenController + AccessibilityService', fileMatch: 'AutomationControllers.kt', behavior: 'Triggers GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN to pair two apps side-by-side.', group: 'device' },
  { id: 37, name: 'Smart Earbuds Hands-Free Mode', kotlinRef: 'AudioSessionRouter.kt + BroadcastReceiver', fileMatch: 'AudioSessionRouter.kt', behavior: 'Auto-switches to private audio notification readout when Bluetooth headset connects.', group: 'core' },
  { id: 38, name: 'Custom Desi Command Aliases', kotlinRef: 'CommandAliasDao + ToolDispatcher.kt', fileMatch: 'UltronDatabase.kt', behavior: 'Maps custom trigger phrases (e.g. Mission Start) to chained device actions.', group: 'core' },
  { id: 39, name: 'Instagram Fast Comment Reply Booster', kotlinRef: 'InstagramCreatorEngine.kt + SafetyGuard.kt', fileMatch: 'InstagramCreatorEngine.kt', behavior: 'Prioritizes early comment replies within the first 30 minutes of posting.', group: 'creator' },
  { id: 40, name: 'Live Screen Math, Code & Homework Solver', kotlinRef: 'ScreenVisionEngine.kt + PromptBuilder.kt', fileMatch: 'ScreenVisionEngine.kt', behavior: 'Solves math equations, code errors, and exam questions visible on screen step-by-step.', group: 'study' },
  { id: 41, name: 'Smart Voice YouTube & Music DJ', kotlinRef: 'DeviceHardwareController.kt + media_control', fileMatch: 'DeviceHardwareController.kt', behavior: 'Controls playback speed, track skipping, and mood playlists by voice.', group: 'device' },
  { id: 42, name: 'Offline Creator Idea Vault', kotlinRef: 'NoteDao + UltronDatabase.kt', fileMatch: 'UltronDatabase.kt', behavior: 'Saves spontaneous Reel scripts and video concepts offline for later review.', group: 'creator' },
  { id: 43, name: 'Custom HUD Orb Size & Mini-Orb Tuner', kotlinRef: 'SecurePrefsManager.kt + UltronOrbEngine.kt', fileMatch: 'UltronOrbEngine.kt', behavior: 'Adjusts 3D Fibonacci orb scale and rotation speed directly from Settings.', group: 'core' },
  { id: 44, name: 'Live Screen Price Comparator', kotlinRef: 'ScreenVisionEngine.kt + open_url', fileMatch: 'ToolDispatcher.kt', behavior: 'Reads product names on Amazon/Flipkart and checks comparative pricing across stores.', group: 'vision' },
  { id: 45, name: 'Instagram Competitor & Viral Niche Analyzer', kotlinRef: 'InstagramCreatorEngine.kt + screen_vision_analyze', fileMatch: 'InstagramCreatorEngine.kt', behavior: 'Analyzes top-performing Reels and hashtags on public creator pages.', group: 'creator' },
  { id: 46, name: 'Smart Voice & Puzzle Wake-Up Alarm', kotlinRef: 'AlarmRingActivity.kt + USE_FULL_SCREEN_INTENT', fileMatch: 'AlarmRingActivity.kt', behavior: 'Full-screen monochrome wake UI requiring a quick math puzzle to dismiss.', group: 'device' },
  { id: 47, name: 'WhatsApp & Instagram Voice-Note Summarizer', kotlinRef: 'VoiceNoteSummarizer + GeminiLiveClient.kt', fileMatch: 'ContentAndStudyControllers.kt', behavior: 'Condenses long incoming audio messages into 2 crisp text lines.', group: 'study' },
  { id: 48, name: 'App-to-App Smart Data Bridge', kotlinRef: 'DataBridgeController + Intent', fileMatch: 'AutomationControllers.kt', behavior: 'Transfers active video links or on-screen addresses directly into WhatsApp or Maps.', group: 'device' },
  { id: 49, name: 'One-Command Guest / Kid Safe Mode', kotlinRef: 'PrivacyShieldController + SecurityScreen.kt', fileMatch: 'SecurityScreen.kt', behavior: 'Locks personal chats, DMs, and private memories when handing phone to others.', group: 'safety' },
  { id: 50, name: 'Instagram Reel Retention & Pacing Coach', kotlinRef: 'InstagramCreatorEngine.kt + screen_vision_analyze', fileMatch: 'InstagramCreatorEngine.kt', behavior: 'Reviews video playback pacing to suggest cuts and visual hooks for higher watch-time.', group: 'creator' },
  { id: 51, name: 'Fake Link & Phishing Scam Guard', kotlinRef: 'SafetyGuard.kt + UltronAccessibilityService.kt', fileMatch: 'SafetyGuard.kt', behavior: 'Scans on-screen messages and URLs for suspicious lottery/phishing patterns and warns Boss.', group: 'safety' },
  { id: 52, name: 'Voice Quick Troubleshooter & Deep Settings', kotlinRef: 'DeviceHardwareController.kt + open_settings', fileMatch: 'DeviceHardwareController.kt', behavior: 'Opens exact Android 13-16 settings pages for network, hotspot, or battery issues.', group: 'device' },
  { id: 53, name: 'Daily Habit & Reel Posting Streak Tracker', kotlinRef: 'StreakDao + HomeHudScreen.kt', fileMatch: 'UltronDatabase.kt', behavior: 'Tracks daily creator/study goals with nightly check-ins on the monochrome HUD.', group: 'creator' },
  { id: 54, name: 'Smart Screenshot Auto-Organizer & Search', kotlinRef: 'GallerySearchController + UltronDatabase.kt', fileMatch: 'SafetyAndDeviceControllers.kt', behavior: 'Tags screenshots into Study, Reels, Bills, and Memes for instant voice retrieval.', group: 'study' },
  { id: 55, name: 'Dynamic Voice Speed (Unlocked 1.0x) & Whisper Mode', kotlinRef: 'AudioPlaybackEngine.kt + AudioCaptureEngine.kt', fileMatch: 'AudioPlaybackEngine.kt', behavior: 'Allows 0.8x-1.5x speed adjustment and lowers reply volume when Boss whispers.', group: 'core' },
  { id: 56, name: 'Instagram 30-Day Viral Series Planner', kotlinRef: 'InstagramCreatorEngine.kt + ReminderDao', fileMatch: 'InstagramCreatorEngine.kt', behavior: 'Builds episode-by-episode content series plans and tracks daily progress.', group: 'creator' },
  { id: 57, name: 'Online Form & Exam Portal Guide', kotlinRef: 'ScreenVisionEngine.kt + PromptBuilder.kt', fileMatch: 'ScreenVisionEngine.kt', behavior: 'Guides document size requirements and field entries on scholarship/exam portals.', group: 'study' },
  { id: 58, name: 'Live Dual-Language Hinglish Subtitle Strip', kotlinRef: 'TeleprompterOverlayService.kt + GeminiLiveClient.kt', fileMatch: 'TeleprompterOverlayService.kt', behavior: 'Displays a compact monochrome translation strip over English videos.', group: 'vision' },
  { id: 59, name: 'Smart Birthday & Festival Wish Sender', kotlinRef: 'ReminderDao + WhatsAppController.kt', fileMatch: 'WhatsAppController.kt', behavior: 'Reminds Boss of upcoming birthdays/festivals and drafts personalized wishes.', group: 'core' },
  { id: 60, name: 'Advanced Torch Level & Screen-Light Controller', kotlinRef: 'DeviceHardwareController.kt', fileMatch: 'DeviceHardwareController.kt', behavior: 'Controls Android 13+ variable flashlight brightness via turnOnTorchWithStrengthLevel.', group: 'device' },
  { id: 61, name: 'Multi-Command Chain Engine', kotlinRef: 'ToolDispatcher.kt + CoroutineScope', fileMatch: 'ToolDispatcher.kt', behavior: 'Executes sequential multi-action voice sentences smoothly in one pass.', group: 'core' },
  { id: 62, name: 'Instagram Reel Audio Beat-Sync & Cut Guide', kotlinRef: 'InstagramCreatorEngine.kt', fileMatch: 'InstagramCreatorEngine.kt', behavior: 'Suggests cut timestamps aligned with music rhythm during video editing.', group: 'creator' },
  { id: 63, name: 'Smart Screen Error & App Crash Explainer', kotlinRef: 'ScreenVisionEngine.kt + UltronAccessibilityService.kt', fileMatch: 'ScreenVisionEngine.kt', behavior: 'Reads on-screen crash dialogs or error codes and explains plain-language fixes.', group: 'study' },
  { id: 64, name: 'WhatsApp Group Poll & Multi-Friend Helper', kotlinRef: 'WhatsAppController.kt + SafetyGuard.kt', fileMatch: 'WhatsAppController.kt', behavior: 'Prepares sequential confirmed messages or polls for multiple contacts.', group: 'core' },
  { id: 65, name: 'Screen Vocabulary & Tech Word Coach', kotlinRef: 'VocabularyDao + MemoryRepository.kt', fileMatch: 'UltronDatabase.kt', behavior: 'Saves unfamiliar on-screen words with Hindi meanings and runs daily revisions.', group: 'study' },
  { id: 66, name: 'Charging Speed & Cable Health Doctor', kotlinRef: 'BatteryMonitor.kt + BatteryManager', fileMatch: 'BatteryMonitor.kt', behavior: 'Monitors charging current/temperature to detect slow cables or adapters.', group: 'device' },
  { id: 67, name: '1-Tap Friend APK Share & Setup Guide', kotlinRef: 'ApkShareController + FileProvider', fileMatch: 'SafetyAndDeviceControllers.kt', behavior: 'Shares clean APK and Android 13-16 permission checklist with friends via ShareSheet.', group: 'device' },
  { id: 68, name: 'Screen Bill, Receipt & Warranty Card Vault', kotlinRef: 'WarrantyVaultDao + AlarmScheduler.kt', fileMatch: 'UltronDatabase.kt', behavior: 'Extracts product purchase dates and sets warranty-expiry alerts automatically.', group: 'device' },
  { id: 69, name: 'Smart Page-Turning PDF & Article Narrator', kotlinRef: 'DocumentNarratorEngine + TextToSpeech', fileMatch: 'ContentAndStudyControllers.kt', behavior: 'Reads documents aloud via built-in TTS while auto-scrolling pages.', group: 'study' },
  { id: 70, name: 'Voice Find My Phone Locator', kotlinRef: 'FindMyPhoneController + AudioManager', fileMatch: 'SafetyAndDeviceControllers.kt', behavior: 'Responds at full volume with torch flash when Boss calls out in the room.', group: 'device' },
  { id: 71, name: 'Live Net Speed & Background Data-Hogger Detector', kotlinRef: 'NetworkMonitor.kt + TrafficStats', fileMatch: 'NetworkMonitor.kt', behavior: 'Checks real-time throughput and reports total RX/TX consumption.', group: 'device' },
  { id: 72, name: 'Voice Train, Bus & Local Route Helper', kotlinRef: 'TransitRouteController + open_url', fileMatch: 'SafetyAndDeviceControllers.kt', behavior: 'Opens live train schedules and Google Maps transit routes via voice.', group: 'device' },
  { id: 73, name: 'Viral Forward & Video Fact-Checker', kotlinRef: 'ScreenVisionEngine.kt + PromptBuilder.kt', fileMatch: 'ScreenVisionEngine.kt', behavior: 'Verifies suspicious WhatsApp/Instagram forwards and explains facts clearly.', group: 'safety' },
  { id: 74, name: 'Safe Voice Auto-Tapper & Game Helper', kotlinRef: 'AutoTapperEngine + UltronAccessibilityService.kt', fileMatch: 'AutomationControllers.kt', behavior: 'Performs user-configured interval taps/swipes until Stop is spoken.', group: 'vision' },
  { id: 75, name: 'Night Eye-Comfort & Ultra-Dim HUD Mode', kotlinRef: 'NightComfortController + Settings.System', fileMatch: 'SafetyAndDeviceControllers.kt', behavior: 'Dims brightness and shifts HUD to ultra-low-glare night mode.', group: 'device' },
  { id: 76, name: 'Encrypted Voice Diary & Weekly Recap', kotlinRef: 'VoiceDiaryDao + SecurePrefsManager.kt', fileMatch: 'UltronDatabase.kt', behavior: 'Records daily voice reflections locally and summarizes weekly wins.', group: 'study' },
  { id: 77, name: 'Instagram Comment-to-DM Growth Helper', kotlinRef: 'InstagramCreatorEngine.kt + SafetyGuard.kt', fileMatch: 'InstagramCreatorEngine.kt', behavior: 'Prepares keyword-triggered DM replies for Reel engagement funnels.', group: 'creator' },
  { id: 78, name: 'Auto Recharge, Electricity & Bill Due-Date Reminder', kotlinRef: 'CallNotificationCoPilot.kt + AlarmScheduler.kt', fileMatch: 'CallNotificationCoPilot.kt', behavior: 'Detects due dates in SMS/screen notices and schedules timely alerts.', group: 'device' },
  { id: 79, name: 'Class Lecture & Meeting Audio Summarizer', kotlinRef: 'LectureSummarizerEngine + NoteDao', fileMatch: 'ContentAndStudyControllers.kt', behavior: 'Captures spoken lectures and saves structured key takeaways.', group: 'study' },
  { id: 80, name: 'Whats On My Screen Gadget, Song & Place Finder', kotlinRef: 'ScreenVisionEngine.kt + screen_vision_analyze', fileMatch: 'ScreenVisionEngine.kt', behavior: 'Identifies items, songs, or landmarks visible during video playback.', group: 'vision' },
  { id: 81, name: 'Smart Last-Talked Friend Reminder', kotlinRef: 'PhoneCallController.kt + CallLog', fileMatch: 'PhoneCallController.kt', behavior: 'Tracks communication gaps and reminds Boss to check in with close contacts.', group: 'core' },
  { id: 82, name: 'Monochrome Charging & Unlock HUD Animation', kotlinRef: 'HomeHudScreen.kt + UltronOrbEngine.kt', fileMatch: 'UltronOrbEngine.kt', behavior: 'Plays a crisp 3D orb telemetry response when active or charging.', group: 'core' },
  { id: 83, name: 'Live Order & Delivery Status Reader', kotlinRef: 'CallNotificationCoPilot.kt + NotificationListener', fileMatch: 'CallNotificationCoPilot.kt', behavior: 'Reads Zomato/Swiggy/Amazon/Flipkart status updates from notifications.', group: 'device' },
  { id: 84, name: 'Voice Image-to-PDF & Notes Compiler', kotlinRef: 'PdfCompilerEngine.kt + PdfDocument', fileMatch: 'PdfCompilerEngine.kt', behavior: 'Combines notes into a clean printable PDF using Android PdfDocument.', group: 'study' },
  { id: 85, name: 'App-Trigger Context Reminders', kotlinRef: 'UltronAccessibilityService.kt + ReminderDao', fileMatch: 'UltronAccessibilityService.kt', behavior: 'Fires reminders when a specific app opens via onAppChangedListener.', group: 'core' },
  { id: 86, name: 'On-Screen Message Tone Polisher', kotlinRef: 'TonePolisherController + type_text', fileMatch: 'ContentAndStudyControllers.kt', behavior: 'Rewrites draft messages into polished English or Hinglish before sending.', group: 'study' },
  { id: 87, name: 'Speaker Dust & Water Ejector Sound Wave', kotlinRef: 'SpeakerCleanerEngine.kt + AudioTrack', fileMatch: 'SpeakerCleanerEngine.kt', behavior: 'Plays a 165Hz low-frequency acoustic pulse to clear water/dust from phone speakers.', group: 'device' },
  { id: 88, name: 'On-Screen QR Code & Safe Link Scanner', kotlinRef: 'ScreenQrScanner.kt + SafetyGuard.kt', fileMatch: 'ScreenQrScanner.kt', behavior: 'Decodes URLs visible on screen and checks link safety against phishing patterns.', group: 'safety' },
  { id: 89, name: 'App Privacy & Hidden Permission Auditor', kotlinRef: 'PrivacyAuditorController + PackageManager', fileMatch: 'SafetyAndDeviceControllers.kt', behavior: 'Lists installed apps holding sensitive mic, camera, or location access.', group: 'safety' },
  { id: 90, name: 'Resume Where I Left Off Bookmark & Multi-User Roster', kotlinRef: 'BookmarkDao + UserRosterManager', fileMatch: 'ContentAndStudyControllers.kt', behavior: 'Saves exact app bookmarks and lets friends switch personalized Boss/nickname profiles.', group: 'core' },
];

export interface ToolSpec {
  id: number;
  name: string;
  args: string;
  behavior: string;
  tier: 'base' | 'pro';
  guarded?: boolean;
}

export const ALL_50_TOOLS: ToolSpec[] = [
  { id: 1, name: 'open_app', args: 'app_name*', behavior: 'Launches installed Android 13-16 apps via scoped intents.', tier: 'base', guarded: true },
  { id: 2, name: 'open_url', args: 'url*', behavior: 'Opens validated http/https URLs in browser.', tier: 'base', guarded: true },
  { id: 3, name: 'media_control', args: 'command*', behavior: 'Dispatches play/pause/next/prev media KeyEvents.', tier: 'base' },
  { id: 4, name: 'set_volume', args: 'percent*, stream', behavior: 'Sets media/alarm/ring/call volume 0-100%.', tier: 'base' },
  { id: 5, name: 'set_flashlight', args: 'enabled*, level', behavior: 'Toggles rear torch and Android 13+ brightness strength.', tier: 'base' },
  { id: 6, name: 'set_alarm', args: 'hour*, minute*, label, daily', behavior: 'Creates Room + AlarmManager IST alarm.', tier: 'base' },
  { id: 7, name: 'set_timer', args: 'seconds*, label', behavior: 'Starts countdown timer via Clock intent.', tier: 'base' },
  { id: 8, name: 'call_contact', args: 'target*, user_confirmed', behavior: 'Searches contacts, blocks emergency numbers, requires confirm.', tier: 'base', guarded: true },
  { id: 9, name: 'set_voice', args: 'voice_name*', behavior: 'Switches live between Zephyr (default) & 7 distinct voices.', tier: 'base' },
  { id: 10, name: 'set_language', args: 'mode*', behavior: 'Switches auto, Hindi, Hinglish, and English modes.', tier: 'base' },
  { id: 11, name: 'inspect_screen', args: '(none)', behavior: 'Reads active UI hierarchy + live vision snapshot.', tier: 'base', guarded: true },
  { id: 12, name: 'tap', args: 'x*, y*, user_confirmed', behavior: 'Dispatches 60ms touch gesture with safety & stale checks.', tier: 'base', guarded: true },
  { id: 13, name: 'type_text', args: 'text*, field, submit', behavior: 'Types into active input node; blocks passwords/cards/OTPs.', tier: 'base', guarded: true },
  { id: 14, name: 'scroll', args: 'direction*, amount', behavior: 'Scrolls active screen up/down/left/right smoothly.', tier: 'base' },
  { id: 15, name: 'press_key', args: 'key*', behavior: 'Triggers BACK, HOME, RECENTS, NOTIFICATIONS, QUICK_SETTINGS.', tier: 'base' },
  { id: 16, name: 'wait', args: 'milliseconds', behavior: 'Waits 100-3000ms for UI transitions to settle.', tier: 'base' },
  { id: 17, name: 'task_done', args: 'summary', behavior: 'Logs verified multi-step task completion and resets LoopGuard.', tier: 'base' },
  { id: 18, name: 'save_memory', args: 'key*, value*, is_private', behavior: 'Stores AES-256 encrypted user memory (Boss: Asad).', tier: 'base' },
  { id: 19, name: 'forget_memory', args: 'query*', behavior: 'Deletes matching encrypted memory entries.', tier: 'base' },
  { id: 20, name: 'list_memories', args: '(none)', behavior: 'Recalls stored non-secret memories.', tier: 'base' },
  { id: 21, name: 'create_reminder', args: 'title*, minutes*, cat, repeat', behavior: 'Schedules smart time or app-open context reminders.', tier: 'base' },
  { id: 22, name: 'get_battery_status', args: '(none)', behavior: 'Reports live battery %, temperature, charging speed & health.', tier: 'base' },
  { id: 23, name: 'get_network_status', args: '(none)', behavior: 'Reports Wi-Fi/5G status, throughput & signal quality.', tier: 'base' },
  { id: 24, name: 'create_note', args: 'content*, title', behavior: 'Creates Room DB voice/text note.', tier: 'base' },
  { id: 25, name: 'create_task', args: 'title*', behavior: 'Adds To-Do checklist item.', tier: 'base' },
  { id: 26, name: 'list_tasks', args: '(none)', behavior: 'Lists pending tasks and daily streaks.', tier: 'base' },
  { id: 27, name: 'volume_step', args: 'action*, stream', behavior: 'Steps volume up/down/mute/unmute.', tier: 'base' },
  { id: 28, name: 'open_youtube_search', args: 'query*', behavior: 'Searches and plays content on YouTube.', tier: 'base' },
  { id: 29, name: 'open_chrome', args: 'url', behavior: 'Opens Chrome with safe URL guard.', tier: 'base', guarded: true },
  { id: 30, name: 'open_settings', args: 'section', behavior: 'Deep-links to exact Android 13-16 Settings screens.', tier: 'base' },
  { id: 31, name: 'whatsapp_prepare_message', args: 'contact*, message*', behavior: 'Opens pre-filled WhatsApp draft requiring confirmation.', tier: 'base', guarded: true },
  { id: 32, name: 'search_contacts', args: 'query*', behavior: 'Searches READ_CONTACTS safely.', tier: 'base' },
  { id: 33, name: 'end_call', args: '(none)', behavior: 'Ends active call when permitted.', tier: 'base' },
  { id: 34, name: 'camera_control', args: 'action*', behavior: 'Launches camera photo/video or Reel framing scanner.', tier: 'base' },
  { id: 35, name: 'tap_by_text', args: 'label*', behavior: 'Clicks matching UI text label or accessible node.', tier: 'base', guarded: true },
  { id: 36, name: 'list_screen_options', args: '(none)', behavior: 'Lists clickable buttons & editable fields on screen.', tier: 'base', guarded: true },
  { id: 37, name: 'modify_alarm', args: 'alarm_id*, hour*, minute*', behavior: 'Updates and reschedules existing alarm.', tier: 'base' },
  { id: 38, name: 'cancel_alarm', args: 'query*', behavior: 'Cancels alarm by ID or label.', tier: 'base' },
  { id: 39, name: 'get_current_datetime', args: '(none)', behavior: 'Returns live IST date, weekday & time.', tier: 'base' },
  { id: 40, name: 'verify_boss_voice_status', args: '(none)', behavior: 'Checks Boss Asad profile & privacy shield status.', tier: 'base' },
  { id: 41, name: 'screen_vision_analyze', args: 'prompt*', behavior: 'Analyzes live screen/camera frame for Co-Pilot, OCR, QR, or study help.', tier: 'pro' },
  { id: 42, name: 'instagram_creator_assist', args: 'mode*, topic', behavior: 'Generates Reel hooks, captions, hashtags, bio audit, or DM/comment drafts.', tier: 'pro' },
  { id: 43, name: 'record_or_run_macro', args: 'action*, macro_name*', behavior: 'Records or replays multi-step UI automation macros.', tier: 'pro' },
  { id: 44, name: 'toggle_teleprompter', args: 'script_text, speed', behavior: 'Shows/hides floating monochrome Reel teleprompter overlay.', tier: 'pro' },
  { id: 45, name: 'set_voice_speed', args: 'speed*', behavior: 'Sets unlocked playback speed (0.8x to 1.5x; default 1.0x).', tier: 'pro' },
  { id: 46, name: 'manage_safety_modes', args: 'mode*, enabled*', behavior: 'Controls Guest Mode, Privacy Shield, Sleep Mode, or Anti-Theft Guard.', tier: 'pro' },
  { id: 47, name: 'compile_pdf_document', args: 'title*, source_type*', behavior: 'Exports voice notes into a clean monochrome PDF.', tier: 'pro' },
  { id: 48, name: 'speaker_eject_wave', args: 'duration_sec', behavior: 'Plays 165Hz acoustic pulse to clear water/dust from speaker.', tier: 'pro' },
  { id: 49, name: 'audit_apps_and_storage', args: 'audit_type*', behavior: 'Finds heavy storage files or sensitive app permissions.', tier: 'pro' },
  { id: 50, name: 'bookmark_screen_state', args: 'action*, label', behavior: 'Saves or resumes exact app/article/video position.', tier: 'pro' },
];

// Exact TypeScript mirror of SafetyGuard.kt for live verification in the HUD.
const BLOCKED_KEYWORDS = [
  'sbi', 'onlinesbi', 'yono', 'hdfc', 'icici', 'imobile', 'axis', 'kotak',
  'phonepe', 'paytm', 'gpay', 'tez', 'google pay', 'bhim', 'cred', 'amazon pay',
  'mobikwik', 'freecharge', 'slice', 'jupiter', 'fi money', 'bajaj finserv',
  'pnb', 'bob world', 'canara', 'union bank', 'indusind', 'yes bank', 'idfc',
  'binance', 'coinbase', 'wazirx', 'coindcx', 'zerodha', 'kite', 'groww', 'upstox',
  'angel one', 'metamask', 'trust wallet', 'paypal', 'stripe', 'revolut',
  'bitwarden', 'lastpass', '1password', 'dashlane', 'keepass', 'enpass',
  'authy', 'google authenticator', 'authenticator', 'microsoft authenticator',
  'nordpass', 'proton pass', 'duo mobile',
];

const RISKY_LABELS = [
  'send', 'post', 'publish', 'pay', 'buy', 'order', 'delete', 'remove', 'unsend',
  'transfer', 'confirm payment', 'place order', 'submit order', 'checkout',
];

const EMERGENCY_NUMBERS = new Set(['100', '101', '102', '108', '112', '911', '999', '181', '1098']);
const SENSITIVE_REGEX = /\b(otp|cvv|pin|password|passcode|mpin|upi\s*pin|secret\s*key|seed\s*phrase)\b/i;
const CARD_REGEX = /(?<!\d)(?:\d[ -]?){13,19}(?!\d)/g;
const PHISHING_KEYWORDS = [
  'lottery', 'won rs', 'claim prize', 'kyc expired', 'bank account blocked',
  'urgent otp', 'free recharge', 'bit.ly/', 'tinyurl.com/', 'apk download', 'click to verify',
];

export function passesLuhn(digits: string): boolean {
  if (digits.length < 13 || digits.length > 19 || /\D/.test(digits)) return false;
  let sum = 0;
  let dbl = false;
  for (let i = digits.length - 1; i >= 0; i--) {
    let n = Number(digits[i]);
    if (dbl) {
      n *= 2;
      if (n > 9) n -= 9;
    }
    sum += n;
    dbl = !dbl;
  }
  return sum % 10 === 0;
}

export function evaluateSafetyInput(input: string) {
  const trimmed = input.trim();
  const lower = trimmed.toLowerCase();
  const digits = trimmed.replace(/\D/g, '');
  const blockedAppHit = BLOCKED_KEYWORDS.find((k) => lower.includes(k)) ?? null;
  const sensitiveWord = SENSITIVE_REGEX.test(trimmed);
  const cardMatch = Array.from(trimmed.matchAll(CARD_REGEX)).find((m) =>
    passesLuhn(m[0].replace(/\D/g, ''))
  );
  const riskyHit = RISKY_LABELS.find((k) => lower.includes(k)) ?? null;
  const emergency = EMERGENCY_NUMBERS.has(digits);
  const phishingHit = PHISHING_KEYWORDS.find((k) => lower.includes(k)) ?? null;

  return {
    blockedAppHit,
    sensitiveWord,
    luhnCardHit: cardMatch ? cardMatch[0] : null,
    riskyHit,
    emergency,
    phishingHit,
    verdict:
      blockedAppHit
        ? 'blocked_app'
        : sensitiveWord || cardMatch
          ? 'blocked_text'
          : emergency
            ? 'blocked_emergency'
            : riskyHit
              ? 'confirmation_required'
              : phishingHit
                ? 'phishing_warning'
                : 'allowed',
  };
}

export function maskApiKey(raw: string): string {
  const t = raw.trim();
  if (!t) return '';
  return t.length <= 4 ? `........${t}` : `........${t.slice(-4)}`;
}
