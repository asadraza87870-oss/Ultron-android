import { useEffect, useRef } from 'react';

export type OrbState = 'standby' | 'listening' | 'thinking' | 'speaking' | 'vision active';

interface SpherePoint {
  x: number;
  y: number;
  z: number;
}

const FIBONACCI_POINTS: SpherePoint[] = (() => {
  const count = 700;
  const goldenAngle = Math.PI * (3 - Math.sqrt(5));
  const pts: SpherePoint[] = [];
  for (let i = 0; i < count; i++) {
    const y = 1 - (i / 699) * 2;
    const radiusAtY = Math.sqrt(Math.max(0, 1 - y * y));
    const theta = goldenAngle * i;
    pts.push({
      x: Math.cos(theta) * radiusAtY,
      y,
      z: Math.sin(theta) * radiusAtY,
    });
  }
  return pts;
})();

interface UltronOrbCanvasProps {
  state: OrbState;
  audioLevel: number;
  darkTheme: boolean;
  orbScale?: number;
  rotationMultiplier?: number;
  size?: number;
}

export function UltronOrbCanvas({
  state,
  audioLevel,
  darkTheme,
  orbScale = 1.0,
  rotationMultiplier = 1.0,
  size = 320,
}: UltronOrbCanvasProps) {
  const orbCanvasRef = useRef<HTMLCanvasElement | null>(null);
  const waveCanvasRef = useRef<HTMLCanvasElement | null>(null);
  const stateRef = useRef<OrbState>(state);
  const levelRef = useRef<number>(audioLevel);
  const darkRef = useRef<boolean>(darkTheme);
  const scaleRef = useRef<number>(orbScale);
  const rotMultRef = useRef<number>(rotationMultiplier);

  stateRef.current = state;
  levelRef.current = audioLevel;
  darkRef.current = darkTheme;
  scaleRef.current = orbScale;
  rotMultRef.current = rotationMultiplier;

  useEffect(() => {
    const prefersReduced = window.matchMedia?.('(prefers-reduced-motion: reduce)').matches ?? false;
    let rotY = 0;
    let phase = 0;
    let currentScale = 1;
    let lastTs = 0;
    let rafId = 0;

    const draw = (ts: number) => {
      const dt = lastTs === 0 ? 0.016 : Math.min(0.05, (ts - lastTs) / 1000);
      lastTs = ts;

      const s = stateRef.current;
      const lvl = Math.max(0, Math.min(1, levelRef.current));
      const dark = darkRef.current;
      const fg = dark ? '#ffffff' : '#000000';
      const sec = '#808080';

      if (!prefersReduced) {
        const angularSpeed =
          (s === 'standby'
            ? 0.22
            : s === 'listening'
              ? 0.48
              : s === 'thinking'
                ? 1.65
                : s === 'speaking'
                  ? 0.72
                  : 0.92) * rotMultRef.current;
        rotY += angularSpeed * dt;
        phase += dt * (s === 'speaking' ? 5.2 : 2.0);
      }

      const rotX = 0.22 + Math.sin(phase * 0.45) * 0.14;
      const targetScale =
        s === 'standby'
          ? 1.0 + Math.sin(phase * 0.9) * 0.025
          : s === 'listening'
            ? 1.0 + lvl * 0.18
            : s === 'thinking'
              ? 0.72
              : s === 'speaking'
                ? 1.02 + lvl * 0.22
                : 0.94 + Math.sin(phase * 1.4) * 0.04;
      currentScale += (targetScale - currentScale) * Math.min(1, dt * 8);

      // Draw 700-dot 3D Fibonacci Sphere
      const orbCanvas = orbCanvasRef.current;
      if (orbCanvas) {
        const dpr = Math.min(window.devicePixelRatio || 1, 2);
        const w = orbCanvas.clientWidth || size;
        const h = orbCanvas.clientHeight || size;
        if (orbCanvas.width !== Math.round(w * dpr) || orbCanvas.height !== Math.round(h * dpr)) {
          orbCanvas.width = Math.round(w * dpr);
          orbCanvas.height = Math.round(h * dpr);
        }
        const ctx = orbCanvas.getContext('2d');
        if (ctx) {
          ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
          ctx.clearRect(0, 0, w, h);

          const cx = w / 2;
          const cy = h / 2;
          const minDim = Math.min(w, h);
          const baseRadius = minDim * 0.36 * scaleRef.current * currentScale;
          const cosY = Math.cos(rotY);
          const sinY = Math.sin(rotY);
          const cosX = Math.cos(rotX);
          const sinX = Math.sin(rotX);
          const standbyAlpha = s === 'standby' ? 0.42 : 1.0;
          const baseDotMin = minDim * 0.0024;
          const baseDotMax = minDim * 0.0095;

          for (let i = 0; i < FIBONACCI_POINTS.length; i++) {
            const pt = FIBONACCI_POINTS[i];
            let spread = 1;
            if (s === 'listening') {
              spread = 1 + lvl * 0.14 * Math.sin(i * 0.37 + phase * 3.1);
            } else if (s === 'speaking') {
              spread = 1 + lvl * 0.18 * Math.cos(i * 0.29 + phase * 2.7);
            } else if (s === 'vision active' && i % 14 === 0) {
              spread = 1.08;
            }

            const px = pt.x * spread;
            const py = pt.y * spread;
            const pz = pt.z * spread;

            const rx = px * cosY - pz * sinY;
            const rz1 = px * sinY + pz * cosY;
            const ry = py * cosX - rz1 * sinX;
            const zRot = py * sinX + rz1 * cosX;

            const perspective = 2.8 / (2.8 - zRot * 0.6);
            const sx = cx + rx * baseRadius * perspective;
            const sy = cy + ry * baseRadius * perspective;

            const depthNorm = Math.max(0, Math.min(1, (zRot + 1) * 0.5));
            const speakingBoost = s === 'speaking' ? 1 + lvl * 0.45 : 1;
            const radius = (baseDotMin + depthNorm * (baseDotMax - baseDotMin)) * speakingBoost;

            const isFront = zRot > 0.05;
            ctx.globalAlpha = isFront
              ? (0.45 + depthNorm * 0.55) * standbyAlpha
              : (0.18 + depthNorm * 0.55) * standbyAlpha;
            ctx.fillStyle = isFront ? fg : sec;
            ctx.beginPath();
            ctx.arc(sx, sy, radius, 0, Math.PI * 2);
            ctx.fill();
          }
          ctx.globalAlpha = 1;
        }
      }

      // Draw crisp 28-bar monochrome audio waveform
      const waveCanvas = waveCanvasRef.current;
      if (waveCanvas) {
        const dpr = Math.min(window.devicePixelRatio || 1, 2);
        const w = waveCanvas.clientWidth || 280;
        const h = waveCanvas.clientHeight || 30;
        if (waveCanvas.width !== Math.round(w * dpr) || waveCanvas.height !== Math.round(h * dpr)) {
          waveCanvas.width = Math.round(w * dpr);
          waveCanvas.height = Math.round(h * dpr);
        }
        const ctx = waveCanvas.getContext('2d');
        if (ctx) {
          ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
          ctx.clearRect(0, 0, w, h);

          const bars = 28;
          const gap = 4;
          const barW = Math.max(1.5, (w - gap * (bars - 1)) / bars);
          const cy = h / 2;
          const waveSpeed =
            s === 'standby' ? 1.1 : s === 'listening' ? 4.2 : s === 'thinking' ? 6.5 : s === 'speaking' ? 7.0 : 3.0;
          const wp = phase * (waveSpeed / 2.0);

          ctx.fillStyle = s === 'standby' ? sec : fg;
          for (let i = 0; i < bars; i++) {
            const norm = (i - (bars - 1) / 2) / ((bars - 1) / 2);
            const env = Math.max(0.18, 1 - norm * norm);
            const wave = Math.abs(Math.sin(wp + i * 0.42));
            let frac = 0.08 + 0.06 * env * wave;
            if (s === 'listening') {
              frac = 0.12 + (0.28 + 0.6 * lvl) * env * wave;
            } else if (s === 'thinking') {
              frac = 0.14 + 0.34 * env * Math.abs(Math.cos(wp * 1.3 - i * 0.3));
            } else if (s === 'speaking') {
              frac = 0.16 + (0.42 + 0.46 * lvl) * env * wave;
            } else if (s === 'vision active') {
              frac = 0.12 + 0.25 * env * wave;
            }
            const bh = Math.max(2, Math.min(h * 0.96, h * frac));
            ctx.fillRect(i * (barW + gap), cy - bh / 2, barW, bh);
          }
        }
      }

      if (!prefersReduced) {
        rafId = requestAnimationFrame(draw);
      }
    };

    rafId = requestAnimationFrame(draw);
    return () => cancelAnimationFrame(rafId);
  }, [size]);

  return (
    <div className="flex flex-col items-center">
      <canvas
        ref={orbCanvasRef}
        style={{ width: size, height: size }}
        className="block max-w-full"
        aria-label="Ultron 700-dot 3D Fibonacci Orb"
      />
      <canvas
        ref={waveCanvasRef}
        className="mt-6 block h-[30px] w-full max-w-[280px]"
        aria-label="Ultron 28-bar monochrome audio waveform"
      />
    </div>
  );
}
