import { useEffect, useRef, useState } from 'react';
import { AdaptiveIconPreview } from './components/AdaptiveIconPreview';
import { ProjectExplorer } from './components/ProjectExplorer';
import { FeaturesView, SafetyView, ToolsView } from './components/SpecsViews';
import { OrbState, UltronOrbCanvas } from './components/UltronOrbCanvas';
import { ULTRON_VOICES, maskApiKey } from './data/ultronSpecs';
import { PROJECT_FILES, downloadAndroidProjectZip } from './utils/projectFiles';

type TabKey = 'hud' | 'files' | 'features' | 'tools' | 'safety';

const ORB_STATES: OrbState[] = ['standby', 'listening', 'thinking', 'speaking', 'vision active'];

export default function App() {
  const [activeTab, setActiveTab] = useState<TabKey>('hud');
  const [darkTheme, setDarkTheme] = useState(true);
  const [orbState, setOrbState] = useState<OrbState>('standby');
  const [audioLevel, setAudioLevel] = useState(0);
  const [micActive, setMicActive] = useState(false);
  const [selectedVoice, setSelectedVoice] = useState('Zephyr');
  const [voiceSpeed, setVoiceSpeed] = useState(1.0);
  const [orbScale, setOrbScale] = useState(1.0);
  const [orbRotation, setOrbRotation] = useState(1.0);
  const [previewingVoice, setPreviewingVoice] = useState<string | null>(null);
  const [fileQuery, setFileQuery] = useState('');
  const [packingZip, setPackingZip] = useState(false);

  // User-supplied API key stored locally (never hardcoded)
  const [storedApiKey, setStoredApiKey] = useState(() => localStorage.getItem('ultron_user_api_key') ?? '');
  const [apiKeyDraft, setApiKeyDraft] = useState('');
  const [wsTestStatus, setWsTestStatus] = useState('');
  const [showKeyEditor, setShowKeyEditor] = useState(false);

  const micCleanupRef = useRef<(() => void) | null>(null);

  useEffect(() => {
    const root = document.documentElement;
    if (darkTheme) {
      root.classList.add('dark');
    } else {
      root.classList.remove('dark');
    }
  }, [darkTheme]);

  useEffect(() => {
    return () => {
      micCleanupRef.current?.();
      window.speechSynthesis?.cancel();
    };
  }, []);

  const toggleMicrophone = async () => {
    if (micActive) {
      micCleanupRef.current?.();
      micCleanupRef.current = null;
      setMicActive(false);
      setAudioLevel(0);
      setOrbState('standby');
      return;
    }

    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      const ctx = new AudioContext();
      const source = ctx.createMediaStreamSource(stream);
      const analyser = ctx.createAnalyser();
      analyser.fftSize = 256;
      source.connect(analyser);
      const data = new Uint8Array(analyser.frequencyBinCount);
      let raf = 0;
      let stopped = false;

      const tick = () => {
        if (stopped) return;
        analyser.getByteTimeDomainData(data);
        let sum = 0;
        for (let i = 0; i < data.length; i++) {
          const v = (data[i] - 128) / 128;
          sum += v * v;
        }
        const rms = Math.min(1, Math.sqrt(sum / data.length) * 3.8);
        setAudioLevel(rms);
        raf = requestAnimationFrame(tick);
      };
      raf = requestAnimationFrame(tick);

      micCleanupRef.current = () => {
        stopped = true;
        cancelAnimationFrame(raf);
        stream.getTracks().forEach((t) => t.stop());
        void ctx.close();
      };
      setMicActive(true);
      setOrbState('listening');
    } catch {
      setMicActive(false);
      setOrbState('standby');
      setWsTestStatus('microphone permission denied');
    }
  };

  const previewVoice = (voiceName: string) => {
    const spec = ULTRON_VOICES.find((v) => v.name === voiceName);
    if (!spec || !('speechSynthesis' in window)) return;
    window.speechSynthesis.cancel();
    const utter = new SpeechSynthesisUtterance(
      `Ready Boss. Asad profile active. This is ${voiceName} voice at ${voiceSpeed.toFixed(1)} speed.`
    );
    utter.rate = Math.max(0.75, Math.min(1.65, voiceSpeed + spec.rateOffset));
    utter.pitch = spec.pitch;
    utter.onstart = () => {
      setPreviewingVoice(voiceName);
      setOrbState('speaking');
      setAudioLevel(0.62);
    };
    utter.onend = () => {
      setPreviewingVoice(null);
      setOrbState(micActive ? 'listening' : 'standby');
      setAudioLevel(0);
    };
    utter.onerror = () => {
      setPreviewingVoice(null);
      setOrbState('standby');
      setAudioLevel(0);
    };
    window.speechSynthesis.speak(utter);
  };

  const runLiveWebSocketTest = (candidate: string) => {
    const key = (candidate || storedApiKey).trim();
    if (!key) {
      setWsTestStatus('paste an api key first');
      return;
    }
    setWsTestStatus('testing websocket...');
    const start = performance.now();
    const ws = new WebSocket(
      `wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.v1beta.GenerativeService.BidiGenerateContent?key=${encodeURIComponent(key)}`
    );

    const timer = window.setTimeout(() => {
      if (ws.readyState !== WebSocket.CLOSED) {
        ws.close();
        setWsTestStatus('timeout waiting for setupcomplete');
      }
    }, 8000);

    ws.onopen = () => {
      ws.send(
        JSON.stringify({
          setup: {
            model: 'models/gemini-3.1-flash-live-preview',
            generationConfig: {
              responseModalities: ['AUDIO'],
              speechConfig: {
                voiceConfig: {
                  prebuiltVoiceConfig: { voiceName: selectedVoice },
                },
              },
            },
          },
        })
      );
    };

    ws.onmessage = async (event) => {
      const text = typeof event.data === 'string' ? event.data : await event.data.text();
      if (text.includes('setupComplete')) {
        window.clearTimeout(timer);
        const ms = Math.max(1, Math.round(performance.now() - start));
        setWsTestStatus(`ok — setupcomplete (${ms}ms)`);
        ws.close(1000, 'test_complete');
      }
    };

    ws.onerror = () => {
      window.clearTimeout(timer);
      setWsTestStatus('websocket failed (check key or network)');
    };

    ws.onclose = (ev) => {
      window.clearTimeout(timer);
      if (ev.code === 1007 || ev.code === 1008) {
        setWsTestStatus(`error ${ev.code}: invalid setup or key`);
      }
    };
  };

  const handleOpenFileFromSpec = (fileMatch: string) => {
    setFileQuery(fileMatch);
    setActiveTab('files');
  };

  const handleZipDownload = async () => {
    setPackingZip(true);
    try {
      await downloadAndroidProjectZip();
    } finally {
      setPackingZip(false);
    }
  };

  const maskedKey = maskApiKey(storedApiKey);
  const statusDisplay =
    orbState === 'standby' && !maskedKey
      ? 'add your api key in settings'
      : orbState;

  return (
    <div className="min-h-screen bg-white text-black transition-colors duration-200 dark:bg-black dark:text-white">
      {/* Strict 3-zone Top Bar Contract */}
      <header className="sticky top-0 z-30 border-b border-[#d9d9d9] bg-white dark:border-[#262626] dark:bg-black">
        <div className="mx-auto flex h-14 max-w-[1320px] items-center justify-between gap-8 px-6">
          <button
            type="button"
            onClick={() => setActiveTab('hud')}
            className="cursor-pointer whitespace-nowrap shrink-0 font-mono text-xs tracking-[2.8px] text-black dark:text-white"
          >
            ultron
          </button>

          <nav className="flex items-center gap-6 overflow-x-auto">
            {(
              [
                ['hud', 'hud'],
                ['files', 'files'],
                ['features', '90 features'],
                ['tools', '50 tools'],
                ['safety', 'safety'],
              ] as const
            ).map(([key, label]) => (
              <button
                key={key}
                type="button"
                onClick={() => setActiveTab(key)}
                className={`cursor-pointer whitespace-nowrap shrink-0 border-b py-1 font-mono text-[11px] tracking-[1.8px] transition-colors ${
                  activeTab === key
                    ? 'border-black text-black dark:border-white dark:text-white'
                    : 'border-transparent text-[#808080] hover:text-black dark:hover:text-white'
                }`}
              >
                {label}
              </button>
            ))}
          </nav>

          <button
            type="button"
            onClick={handleZipDownload}
            disabled={packingZip}
            className="cursor-pointer whitespace-nowrap shrink-0 border border-black bg-black px-4 py-1.5 font-mono text-[11px] tracking-[1.6px] text-white transition-opacity hover:opacity-80 disabled:opacity-50 dark:border-white dark:bg-white dark:text-black"
          >
            {packingZip ? 'packing...' : 'download zip'}
          </button>
        </div>
      </header>

      <main className="mx-auto max-w-[1320px] px-6 py-8">
        {activeTab === 'hud' && (
          <div className="space-y-10">
            <div className="grid grid-cols-1 items-stretch gap-8 lg:grid-cols-12">
              {/* Left Focal Anchor: 700-dot 3D Fibonacci Orb + 28-bar Waveform */}
              <section className="flex flex-col justify-between border border-[#d9d9d9] p-6 dark:border-[#262626] lg:col-span-6">
                <div className="flex items-center justify-between gap-4">
                  <span className="font-mono text-[11px] tracking-[2.4px] text-[#808080]">
                    home hud · 700-dot orb
                  </span>
                  <button
                    type="button"
                    onClick={() => setDarkTheme((d) => !d)}
                    className="cursor-pointer whitespace-nowrap font-mono text-[11px] tracking-[1.8px] text-[#808080] hover:text-black dark:hover:text-white"
                  >
                    theme: {darkTheme ? 'black' : 'white'}
                  </button>
                </div>

                <div className="flex flex-1 flex-col items-center justify-center py-8">
                  <button
                    type="button"
                    onClick={toggleMicrophone}
                    className="cursor-pointer focus:outline-none focus-visible:ring-1 focus-visible:ring-black dark:focus-visible:ring-white"
                    aria-label="Toggle microphone listening"
                  >
                    <UltronOrbCanvas
                      state={orbState}
                      audioLevel={micActive ? audioLevel : orbState === 'speaking' ? 0.52 : orbState === 'thinking' ? 0.4 : 0.08}
                      darkTheme={darkTheme}
                      orbScale={orbScale}
                      rotationMultiplier={orbRotation}
                      size={320}
                    />
                  </button>

                  <p className="mt-5 font-mono text-[11px] tracking-[2.4px] text-[#808080]">
                    {statusDisplay}
                  </p>
                </div>

                {/* State selector & minimal mic controls */}
                <div className="space-y-4 border-t border-[#d9d9d9] pt-4 dark:border-[#262626]">
                  <div className="flex flex-wrap items-center justify-between gap-2">
                    {ORB_STATES.map((st) => (
                      <button
                        key={st}
                        type="button"
                        onClick={() => {
                          if (micActive && st === 'standby') {
                            void toggleMicrophone();
                          }
                          setOrbState(st);
                        }}
                        className={`cursor-pointer whitespace-nowrap px-2.5 py-1 font-mono text-[10px] tracking-[1.4px] transition-colors ${
                          orbState === st
                            ? 'border border-black text-black dark:border-white dark:text-white'
                            : 'border border-transparent text-[#808080] hover:text-black dark:hover:text-white'
                        }`}
                      >
                        {st}
                      </button>
                    ))}
                  </div>

                  <div className="flex items-center justify-between border-t border-[#d9d9d9] pt-4 dark:border-[#262626]">
                    <button
                      type="button"
                      onClick={toggleMicrophone}
                      className="cursor-pointer whitespace-nowrap font-mono text-[11px] tracking-[2px] text-black hover:opacity-70 dark:text-white"
                    >
                      {micActive ? 'mic on' : 'mic off'}
                    </button>
                    <button
                      type="button"
                      onClick={() => setActiveTab('files')}
                      className="cursor-pointer whitespace-nowrap font-mono text-[11px] tracking-[2px] text-[#808080] hover:text-black dark:hover:text-white"
                    >
                      {PROJECT_FILES.length} kotlin & xml files →
                    </button>
                  </div>
                </div>
              </section>

              {/* Right Column: Settings, API Key, 8 Voices (Zephyr Default), Unlocked Speed */}
              <section className="flex flex-col justify-between space-y-6 lg:col-span-6">
                <div className="border border-[#d9d9d9] p-6 dark:border-[#262626]">
                  <div className="flex items-center justify-between border-b border-[#d9d9d9] pb-4 dark:border-[#262626]">
                    <span className="font-mono text-[11px] tracking-[2.4px] text-[#808080]">
                      settings · com.ultron.assistant
                    </span>
                    <span className="font-mono text-[10px] tracking-[1.6px] text-[#808080]">
                      boss · asad
                    </span>
                  </div>

                  {/* API Key row */}
                  <div className="border-b border-[#d9d9d9] py-4 dark:border-[#262626]">
                    <button
                      type="button"
                      onClick={() => setShowKeyEditor((v) => !v)}
                      className="flex w-full cursor-pointer items-center justify-between text-left"
                    >
                      <span className="font-mono text-[11px] tracking-[2.2px] text-black dark:text-white">
                        api key
                      </span>
                      <span className="font-mono text-xs text-[#808080]">
                        {maskedKey || 'not set'}
                      </span>
                    </button>

                    {showKeyEditor && (
                      <div className="mt-4 space-y-3 border border-[#d9d9d9] p-3 dark:border-[#262626]">
                        <input
                          type="password"
                          value={apiKeyDraft}
                          onChange={(e) => setApiKeyDraft(e.target.value.trim())}
                          placeholder="paste gemini api key"
                          className="w-full border border-[#d9d9d9] bg-transparent px-3 py-2 font-mono text-xs text-black outline-none focus:border-black dark:border-[#262626] dark:text-white dark:focus:border-white"
                        />
                        <div className="flex flex-wrap items-center justify-between gap-2 font-mono text-[10px] tracking-[1.6px]">
                          <button
                            type="button"
                            onClick={async () => {
                              const txt = await navigator.clipboard.readText();
                              setApiKeyDraft(txt.trim());
                            }}
                            className="cursor-pointer text-black dark:text-white"
                          >
                            paste
                          </button>
                          <button
                            type="button"
                            onClick={() => {
                              setApiKeyDraft('');
                              setStoredApiKey('');
                              localStorage.removeItem('ultron_user_api_key');
                              setWsTestStatus('cleared');
                            }}
                            className="cursor-pointer text-[#808080] hover:text-black dark:hover:text-white"
                          >
                            clear
                          </button>
                          <button
                            type="button"
                            onClick={() => runLiveWebSocketTest(apiKeyDraft)}
                            className="cursor-pointer text-black dark:text-white"
                          >
                            test ws
                          </button>
                          <button
                            type="button"
                            onClick={() => {
                              if (apiKeyDraft) {
                                setStoredApiKey(apiKeyDraft);
                                localStorage.setItem('ultron_user_api_key', apiKeyDraft);
                                setApiKeyDraft('');
                              }
                              setShowKeyEditor(false);
                            }}
                            className="cursor-pointer text-black underline dark:text-white"
                          >
                            save
                          </button>
                        </div>
                        {wsTestStatus && (
                          <p className="font-mono text-[10px] text-[#808080]">{wsTestStatus}</p>
                        )}
                      </div>
                    )}
                  </div>

                  {/* Unlocked Speed Slider */}
                  <div className="border-b border-[#d9d9d9] py-4 dark:border-[#262626]">
                    <div className="mb-3 flex items-center justify-between">
                      <span className="font-mono text-[11px] tracking-[2.2px] text-black dark:text-white">
                        speed
                      </span>
                      <span className="font-mono text-xs tabular-nums text-[#808080]">
                        {voiceSpeed.toFixed(1)}x (unlocked)
                      </span>
                    </div>
                    <input
                      type="range"
                      min={0.8}
                      max={1.5}
                      step={0.1}
                      value={voiceSpeed}
                      onChange={(e) => setVoiceSpeed(Number(e.target.value))}
                      className="ultron-slider"
                      aria-label="Unlocked voice playback speed"
                    />
                  </div>

                  {/* Orb Scale & Rotation Speed */}
                  <div className="grid grid-cols-1 gap-4 border-b border-[#d9d9d9] py-4 dark:border-[#262626] sm:grid-cols-2">
                    <div>
                      <div className="mb-2 flex justify-between font-mono text-[10px] text-[#808080]">
                        <span>orb scale</span>
                        <span className="tabular-nums">{orbScale.toFixed(2)}x</span>
                      </div>
                      <input
                        type="range"
                        min={0.7}
                        max={1.2}
                        step={0.05}
                        value={orbScale}
                        onChange={(e) => setOrbScale(Number(e.target.value))}
                        className="ultron-slider"
                        aria-label="Orb scale"
                      />
                    </div>
                    <div>
                      <div className="mb-2 flex justify-between font-mono text-[10px] text-[#808080]">
                        <span>rotation</span>
                        <span className="tabular-nums">{orbRotation.toFixed(2)}x</span>
                      </div>
                      <input
                        type="range"
                        min={0.5}
                        max={2.0}
                        step={0.1}
                        value={orbRotation}
                        onChange={(e) => setOrbRotation(Number(e.target.value))}
                        className="ultron-slider"
                        aria-label="Orb rotation speed"
                      />
                    </div>
                  </div>

                  {/* 8 Voices — Zephyr default pinned at top */}
                  <div className="pt-4">
                    <div className="mb-2 flex items-center justify-between">
                      <span className="font-mono text-[11px] tracking-[2.4px] text-[#808080]">
                        8 gemini live voices
                      </span>
                      <span className="font-mono text-[10px] text-[#808080]">
                        default: zephyr
                      </span>
                    </div>
                    <div className="divide-y divide-[#d9d9d9] dark:divide-[#262626]">
                      {ULTRON_VOICES.map((v) => {
                        const active = selectedVoice === v.name;
                        const playing = previewingVoice === v.name;
                        return (
                          <div
                            key={v.name}
                            className="flex items-center justify-between gap-4 py-2.5"
                          >
                            <button
                              type="button"
                              onClick={() => setSelectedVoice(v.name)}
                              className="flex min-w-0 flex-1 cursor-pointer items-baseline gap-3 text-left"
                            >
                              <span
                                className={`text-sm ${
                                  active
                                    ? 'text-black dark:text-white'
                                    : 'text-[#808080] hover:text-black dark:hover:text-white'
                                }`}
                              >
                                {v.name.toLowerCase()}
                                {v.isDefault ? ' — default' : ''}
                              </span>
                              <span className="truncate font-mono text-[10px] text-[#808080]">
                                {v.profile}
                              </span>
                            </button>
                            <div className="flex shrink-0 items-center gap-4 font-mono text-[10px] tracking-[1.4px]">
                              <button
                                type="button"
                                onClick={() => previewVoice(v.name)}
                                className="cursor-pointer text-[#808080] hover:text-black dark:hover:text-white"
                              >
                                {playing ? 'playing' : 'preview'}
                              </button>
                              <span
                                className={
                                  active ? 'text-black dark:text-white' : 'text-[#808080]'
                                }
                              >
                                {active ? 'active' : 'select'}
                              </span>
                            </div>
                          </div>
                        );
                      })}
                    </div>
                  </div>
                </div>

                <AdaptiveIconPreview />
              </section>
            </div>

            {/* Bottom 4-column Architectural Spec Strip */}
            <div className="grid grid-cols-2 border border-[#d9d9d9] dark:border-[#262626] lg:grid-cols-4">
              <SpecCell
                label="target sdk"
                value="API 33–36"
                sub="Android 13 to Android 16"
              />
              <SpecCell
                label="project files"
                value={`${PROJECT_FILES.length} files`}
                sub="Kotlin, Compose, Gradle, XML, Tests"
              />
              <SpecCell
                label="pro upgrades"
                value="90 features"
                sub="Mapped to real Kotlin controllers"
              />
              <SpecCell
                label="gemini live tools"
                value="50 tools"
                sub="40 base + 10 v3.0 Pro + SafetyGuard"
              />
            </div>
          </div>
        )}

        {activeTab === 'files' && <ProjectExplorer initialFileQuery={fileQuery} />}
        {activeTab === 'features' && <FeaturesView onOpenFile={handleOpenFileFromSpec} />}
        {activeTab === 'tools' && <ToolsView onOpenFile={handleOpenFileFromSpec} />}
        {activeTab === 'safety' && <SafetyView />}
      </main>
    </div>
  );
}

function SpecCell({ label, value, sub }: { label: string; value: string; sub: string }) {
  return (
    <div className="border-b border-r border-[#d9d9d9] p-5 last:border-r-0 dark:border-[#262626] lg:border-b-0">
      <p className="font-mono text-[10px] tracking-[2px] text-[#808080]">{label}</p>
      <p className="mt-2 text-2xl font-light tabular-nums tracking-tight text-black dark:text-white">
        {value}
      </p>
      <p className="mt-1 text-xs text-[#808080]">{sub}</p>
    </div>
  );
}
