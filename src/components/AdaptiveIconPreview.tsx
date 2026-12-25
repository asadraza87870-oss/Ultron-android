import { useMemo, useState } from 'react';

export function AdaptiveIconPreview() {
  const [showSafeZone, setShowSafeZone] = useState(true);

  const { frontDots, backDots } = useMemo(() => {
    const count = 120;
    const golden = Math.PI * (3 - Math.sqrt(5));
    const front: { cx: number; cy: number; r: number }[] = [];
    const back: { cx: number; cy: number; r: number }[] = [];

    for (let i = 0; i < count; i++) {
      const y = 1 - (i / (count - 1)) * 2;
      const rY = Math.sqrt(Math.max(0, 1 - y * y));
      const theta = golden * i;
      const x = Math.cos(theta) * rY;
      const z = Math.sin(theta) * rY;
      const persp = 2.8 / (2.8 - z * 0.6);
      const cx = 54 + x * 24 * persp;
      const cy = 54 + y * 24 * persp;
      if (z >= 0) {
        front.push({ cx, cy, r: 1.65 + z * 0.75 });
      } else {
        back.push({ cx, cy, r: 0.9 + (z + 1) * 0.4 });
      }
    }
    return { frontDots: front, backDots: back };
  }, []);

  return (
    <div className="border border-[#d9d9d9] p-5 dark:border-[#262626]">
      <div className="flex items-center justify-between gap-4">
        <span className="font-mono text-[11px] tracking-[2.4px] text-[#808080]">
          adaptive icon (108×108)
        </span>
        <button
          type="button"
          onClick={() => setShowSafeZone((v) => !v)}
          className="cursor-pointer whitespace-nowrap font-mono text-[11px] tracking-[1.8px] text-black hover:opacity-70 dark:text-white"
        >
          {showSafeZone ? 'hide grid' : 'show grid'}
        </button>
      </div>

      <div className="mt-4 flex flex-wrap items-center gap-6">
        <svg
          viewBox="0 0 108 108"
          className="h-24 w-24 shrink-0 border border-[#262626] bg-black"
          role="img"
          aria-label="Ultron adaptive vector launcher icon"
        >
          <rect x="0" y="0" width="108" height="108" fill="#000000" />
          {showSafeZone && (
            <>
              <rect
                x="24"
                y="24"
                width="60"
                height="60"
                fill="none"
                stroke="#262626"
                strokeWidth="0.8"
                strokeDasharray="2 2"
              />
              <circle cx="54" cy="54" r="30" fill="none" stroke="#262626" strokeWidth="0.6" />
            </>
          )}
          {backDots.map((d, i) => (
            <circle key={`b-${i}`} cx={d.cx} cy={d.cy} r={d.r} fill="#808080" />
          ))}
          {frontDots.map((d, i) => (
            <circle key={`f-${i}`} cx={d.cx} cy={d.cy} r={d.r} fill="#FFFFFF" />
          ))}
        </svg>

        <div className="min-w-0 flex-1 space-y-1.5 text-sm leading-relaxed text-[#808080]">
          <p className="text-black dark:text-white">ic_launcher_foreground.xml</p>
          <p>Solid #000000 background canvas. 120 monochrome Fibonacci dots centered in safe zone 24..84.</p>
          <p className="font-mono text-[11px] tabular-nums">
            front: #FFFFFF r 1.65–2.40 · rim: #808080 r 0.90–1.30
          </p>
        </div>
      </div>
    </div>
  );
}
