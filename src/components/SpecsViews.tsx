import { useMemo, useState } from 'react';
import { Search } from 'lucide-react';
import {
  ALL_50_TOOLS,
  ALL_90_FEATURES,
  ProFeatureSpec,
  evaluateSafetyInput,
} from '../data/ultronSpecs';

interface FeaturesViewProps {
  onOpenFile: (fileName: string) => void;
}

const FEATURE_GROUPS: Array<'all' | ProFeatureSpec['group']> = [
  'all',
  'core',
  'creator',
  'vision',
  'device',
  'safety',
  'study',
];

export function FeaturesView({ onOpenFile }: FeaturesViewProps) {
  const [group, setGroup] = useState<'all' | ProFeatureSpec['group']>('all');
  const [query, setQuery] = useState('');

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return ALL_90_FEATURES.filter((f) => {
      const gOk = group === 'all' || f.group === group;
      const qOk =
        !q ||
        f.name.toLowerCase().includes(q) ||
        f.kotlinRef.toLowerCase().includes(q) ||
        f.behavior.toLowerCase().includes(q);
      return gOk && qOk;
    });
  }, [group, query]);

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-4 border-b border-[#d9d9d9] pb-4 dark:border-[#262626]">
        <div>
          <p className="font-mono text-[11px] tracking-[2.4px] text-[#808080]">
            section 6 specification
          </p>
          <h2 className="mt-1 text-2xl font-light tracking-tight text-black dark:text-white">
            90 Ultron Pro Upgrades
          </h2>
          <p className="mt-1 font-mono text-xs tabular-nums text-[#808080]">
            showing {filtered.length} of {ALL_90_FEATURES.length} · click any row to inspect its Kotlin file
          </p>
        </div>

        <div className="relative w-full sm:w-72">
          <Search className="pointer-events-none absolute left-3 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-[#808080]" />
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="search 90 features..."
            className="w-full border border-[#d9d9d9] bg-transparent py-2 pl-9 pr-3 font-mono text-xs text-black outline-none placeholder:text-[#808080] focus:border-black dark:border-[#262626] dark:text-white dark:focus:border-white"
          />
        </div>
      </div>

      <div className="flex flex-wrap gap-1">
        {FEATURE_GROUPS.map((g) => (
          <button
            key={g}
            type="button"
            onClick={() => setGroup(g)}
            className={`cursor-pointer whitespace-nowrap px-3 py-1.5 font-mono text-[10px] tracking-[1.6px] ${
              group === g
                ? 'border border-black text-black dark:border-white dark:text-white'
                : 'border border-transparent text-[#808080] hover:text-black dark:hover:text-white'
            }`}
          >
            {g}
          </button>
        ))}
      </div>

      <div className="overflow-x-auto border border-[#d9d9d9] dark:border-[#262626]">
        <table className="w-full border-collapse text-left">
          <thead>
            <tr className="border-b border-[#d9d9d9] font-mono text-[10px] tracking-[1.8px] text-[#808080] dark:border-[#262626]">
              <th className="px-4 py-3 font-normal">#</th>
              <th className="px-4 py-3 font-normal">feature</th>
              <th className="px-4 py-3 font-normal">kotlin class / api</th>
              <th className="px-4 py-3 font-normal">behavior</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-[#d9d9d9] dark:divide-[#262626]">
            {filtered.map((f) => (
              <tr
                key={f.id}
                onClick={() => onOpenFile(f.fileMatch)}
                className="cursor-pointer transition-colors hover:bg-black/5 dark:hover:bg-white/5"
              >
                <td className="whitespace-nowrap px-4 py-3 font-mono text-xs tabular-nums text-[#808080]">
                  {String(f.id).padStart(2, '0')}
                </td>
                <td className="px-4 py-3 text-sm font-light text-black dark:text-white">
                  {f.name}
                </td>
                <td className="px-4 py-3 font-mono text-xs text-[#808080]">{f.kotlinRef}</td>
                <td className="px-4 py-3 text-xs leading-relaxed text-[#808080]">{f.behavior}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export function ToolsView({ onOpenFile }: FeaturesViewProps) {
  const [tier, setTier] = useState<'all' | 'base' | 'pro'>('all');
  const [query, setQuery] = useState('');

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return ALL_50_TOOLS.filter((t) => {
      const tOk = tier === 'all' || t.tier === tier;
      const qOk =
        !q ||
        t.name.toLowerCase().includes(q) ||
        t.args.toLowerCase().includes(q) ||
        t.behavior.toLowerCase().includes(q);
      return tOk && qOk;
    });
  }, [tier, query]);

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-end justify-between gap-4 border-b border-[#d9d9d9] pb-4 dark:border-[#262626]">
        <div>
          <p className="font-mono text-[11px] tracking-[2.4px] text-[#808080]">
            section 7 reference
          </p>
          <h2 className="mt-1 text-2xl font-light tracking-tight text-black dark:text-white">
            50 Gemini Live Tools
          </h2>
          <p className="mt-1 font-mono text-xs tabular-nums text-[#808080]">
            40 base Android tools + 10 Ultron v3.0 Pro tools · ToolDeclarations.kt & ToolDispatcher.kt
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <button
            type="button"
            onClick={() => onOpenFile('ToolDeclarations.kt')}
            className="cursor-pointer whitespace-nowrap border border-[#d9d9d9] px-3 py-2 font-mono text-[10px] tracking-[1.6px] text-black hover:border-black dark:border-[#262626] dark:text-white dark:hover:border-white"
          >
            open declarations
          </button>
          <div className="relative w-60">
            <Search className="pointer-events-none absolute left-3 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-[#808080]" />
            <input
              type="text"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder="search tools..."
              className="w-full border border-[#d9d9d9] bg-transparent py-2 pl-9 pr-3 font-mono text-xs text-black outline-none placeholder:text-[#808080] focus:border-black dark:border-[#262626] dark:text-white dark:focus:border-white"
            />
          </div>
        </div>
      </div>

      <div className="flex gap-1">
        {(['all', 'base', 'pro'] as const).map((t) => (
          <button
            key={t}
            type="button"
            onClick={() => setTier(t)}
            className={`cursor-pointer whitespace-nowrap px-3 py-1.5 font-mono text-[10px] tracking-[1.6px] ${
              tier === t
                ? 'border border-black text-black dark:border-white dark:text-white'
                : 'border border-transparent text-[#808080] hover:text-black dark:hover:text-white'
            }`}
          >
            {t === 'all' ? 'all (50)' : t === 'base' ? 'base (01–40)' : 'v3.0 pro (41–50)'}
          </button>
        ))}
      </div>

      <div className="overflow-x-auto border border-[#d9d9d9] dark:border-[#262626]">
        <table className="w-full border-collapse text-left">
          <thead>
            <tr className="border-b border-[#d9d9d9] font-mono text-[10px] tracking-[1.8px] text-[#808080] dark:border-[#262626]">
              <th className="px-4 py-3 font-normal">#</th>
              <th className="px-4 py-3 font-normal">tool name</th>
              <th className="px-4 py-3 font-normal">arguments (* required)</th>
              <th className="px-4 py-3 font-normal">executed behavior</th>
              <th className="px-4 py-3 font-normal">gate</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-[#d9d9d9] dark:divide-[#262626]">
            {filtered.map((t) => (
              <tr
                key={t.id}
                onClick={() => onOpenFile('ToolDispatcher.kt')}
                className="cursor-pointer transition-colors hover:bg-black/5 dark:hover:bg-white/5"
              >
                <td className="whitespace-nowrap px-4 py-3 font-mono text-xs tabular-nums text-[#808080]">
                  {String(t.id).padStart(2, '0')}
                </td>
                <td className="whitespace-nowrap px-4 py-3 font-mono text-xs text-black dark:text-white">
                  {t.name}
                </td>
                <td className="px-4 py-3 font-mono text-xs text-[#808080]">{t.args}</td>
                <td className="px-4 py-3 text-xs leading-relaxed text-[#808080]">{t.behavior}</td>
                <td className="whitespace-nowrap px-4 py-3 font-mono text-[10px] text-[#808080]">
                  {t.guarded ? 'safetyguard' : 'direct'}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

const SAFETY_SAMPLES = [
  'PhonePe',
  'com.sbi.lotusintouch',
  'Bitwarden',
  'My OTP is 492811',
  '4111 1111 1111 1111',
  'Send WhatsApp Message',
  '112',
  'Urgent KYC expired click bit.ly/verify',
  'Open Instagram Camera',
];

export function SafetyView() {
  const [sample, setSample] = useState('PhonePe');
  const verdict = useMemo(() => evaluateSafetyInput(sample), [sample]);

  return (
    <div className="grid grid-cols-1 gap-8 lg:grid-cols-12">
      <div className="space-y-6 lg:col-span-7">
        <div className="border-b border-[#d9d9d9] pb-4 dark:border-[#262626]">
          <p className="font-mono text-[11px] tracking-[2.4px] text-[#808080]">
            section 5b live verifier
          </p>
          <h2 className="mt-1 text-2xl font-light tracking-tight text-black dark:text-white">
            SafetyGuard Enforcement Tester
          </h2>
          <p className="mt-1 text-sm text-[#808080]">
            Test app names, packages, numbers, messages, or Luhn card digits against the exact rules compiled into SafetyGuard.kt.
          </p>
        </div>

        <div className="space-y-3">
          <label
            htmlFor="safety-input"
            className="block font-mono text-[11px] tracking-[2px] text-[#808080]"
          >
            test input (app, package, text, or number)
          </label>
          <input
            id="safety-input"
            type="text"
            value={sample}
            onChange={(e) => setSample(e.target.value)}
            className="w-full border border-[#d9d9d9] bg-transparent px-4 py-3 font-mono text-sm text-black outline-none focus:border-black dark:border-[#262626] dark:text-white dark:focus:border-white"
          />
          <div className="flex flex-wrap gap-2">
            {SAFETY_SAMPLES.map((s) => (
              <button
                key={s}
                type="button"
                onClick={() => setSample(s)}
                className="cursor-pointer border border-[#d9d9d9] px-2.5 py-1 font-mono text-[10px] text-[#808080] hover:border-black hover:text-black dark:border-[#262626] dark:hover:border-white dark:hover:text-white"
              >
                {s}
              </button>
            ))}
          </div>
        </div>

        <div className="border border-[#d9d9d9] p-5 dark:border-[#262626]">
          <div className="flex items-center justify-between border-b border-[#d9d9d9] pb-3 dark:border-[#262626]">
            <span className="font-mono text-[11px] tracking-[2px] text-[#808080]">verdict</span>
            <span className="font-mono text-xs text-black dark:text-white">{verdict.verdict}</span>
          </div>
          <div className="mt-4 grid grid-cols-1 gap-3 text-xs sm:grid-cols-2">
            <RuleStatus label="banking / upi / wallet app" hit={Boolean(verdict.blockedAppHit)} detail={verdict.blockedAppHit ?? 'clear'} />
            <RuleStatus label="otp / pin / cvv / password" hit={verdict.sensitiveWord} detail={verdict.sensitiveWord ? 'blocked' : 'clear'} />
            <RuleStatus label="luhn 13–19 digit card" hit={Boolean(verdict.luhnCardHit)} detail={verdict.luhnCardHit ?? 'clear'} />
            <RuleStatus label="user_confirmed=true gate" hit={Boolean(verdict.riskyHit)} detail={verdict.riskyHit ?? 'clear'} />
            <RuleStatus label="emergency dial block" hit={verdict.emergency} detail={verdict.emergency ? 'manual only' : 'clear'} />
            <RuleStatus label="phishing pattern scan" hit={Boolean(verdict.phishingHit)} detail={verdict.phishingHit ?? 'clear'} />
          </div>
        </div>
      </div>

      <div className="space-y-6 lg:col-span-5">
        <div className="border border-[#d9d9d9] p-5 dark:border-[#262626]">
          <p className="font-mono text-[11px] tracking-[2.4px] text-[#808080]">
            runtime safety limits
          </p>
          <div className="mt-4 divide-y divide-[#d9d9d9] text-sm dark:divide-[#262626]">
            <LimitRow label="max automation loop budget" value="25 steps" />
            <LimitRow label="stuck repeat detector" value="3 repeats" />
            <LimitRow label="per-tool execution timeout" value="5,000 ms" />
            <LimitRow label="silence return to standby" value="10,000 ms" />
            <LimitRow label="start chime echo mute" value="180 ms" />
            <LimitRow label="vision frame max edge" value="768 px (65% jpeg)" />
          </div>
        </div>

        <div className="border border-[#d9d9d9] p-5 dark:border-[#262626]">
          <p className="font-mono text-[11px] tracking-[2.4px] text-[#808080]">
            android 13–16 restricted settings guide
          </p>
          <ol className="mt-4 space-y-2.5 text-sm leading-relaxed text-[#808080]">
            <li>1. Install APK built with minSdk 33 / targetSdk 36.</li>
            <li>2. Paste Gemini API key in Settings and verify setupComplete OK.</li>
            <li>3. Grant Microphone, Notifications, and Unrestricted Battery.</li>
            <li>4. Android 13+: Open App Info → three dots → Allow restricted settings.</li>
            <li>5. Enable Ultron in Accessibility settings for phone control.</li>
            <li>6. Enable MediaProjection only when using Live Screen Co-Pilot.</li>
          </ol>
        </div>
      </div>
    </div>
  );
}

function RuleStatus({ label, hit, detail }: { label: string; hit: boolean; detail: string }) {
  return (
    <div className="flex items-center justify-between gap-3 border border-[#d9d9d9] px-3 py-2.5 dark:border-[#262626]">
      <span className="font-mono text-[10px] text-[#808080]">{label}</span>
      <span
        className={`shrink-0 font-mono text-[10px] ${
          hit ? 'text-black underline dark:text-white' : 'text-[#808080]'
        }`}
      >
        {detail}
      </span>
    </div>
  );
}

function LimitRow({ label, value }: { label: string; value: string }) {
  return (
    <div className="flex items-center justify-between py-2.5">
      <span className="text-[#808080]">{label}</span>
      <span className="font-mono text-xs tabular-nums text-black dark:text-white">{value}</span>
    </div>
  );
}
