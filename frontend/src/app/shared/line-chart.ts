import { Component, computed, input } from '@angular/core';

export interface ChartPoint { label: string; open: number; close: number | null; }
interface Pt { x: number; y: number; v: number; label: string; }

@Component({
  selector: 'app-line-chart',
  template: `
    @if (model(); as m) {
      <svg viewBox="0 0 640 260" class="chart" role="img" aria-label="Price chart">
        <defs>
          <linearGradient id="gArea" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0%" stop-color="#1f8a5b" stop-opacity=".28" />
            <stop offset="100%" stop-color="#1f8a5b" stop-opacity="0" />
          </linearGradient>
        </defs>
        @for (g of m.grid; track $index) {
          <line x1="48" x2="624" [attr.y1]="g.y" [attr.y2]="g.y" class="grid" />
          <text x="40" [attr.y]="g.y + 4" text-anchor="end" class="axis">{{ g.label }}</text>
        }
        @for (t of m.xLabels; track $index) {
          <text [attr.x]="t.x" y="252" text-anchor="middle" class="axis">{{ t.label }}</text>
        }
        <path [attr.d]="m.area" fill="url(#gArea)" />
        <path [attr.d]="m.openPath" class="line open" />
        @if (m.closePath) {
          <path [attr.d]="m.closePath" class="line close" />
        }
        @for (p of m.open; track $index) {
          <circle [attr.cx]="p.x" [attr.cy]="p.y" r="3.6" class="dot open"><title>{{ p.label }}: open Rs {{ p.v }}</title></circle>
        }
        @for (p of m.close; track $index) {
          <circle [attr.cx]="p.x" [attr.cy]="p.y" r="3.6" class="dot close"><title>{{ p.label }}: close Rs {{ p.v }}</title></circle>
        }
      </svg>
      <div class="legend"><span><i class="lg open"></i>Open</span><span><i class="lg close"></i>Close</span></div>
    } @else {
      <div class="empty"><span class="ms">show_chart</span><p>No price data in this range</p></div>
    }
  `,
})
export class LineChart {
  data = input<ChartPoint[]>([]);

  model = computed(() => {
    const d = this.data();
    if (!d.length) return null;
    const W = 640, H = 260, L = 48, R = 16, T = 16, B = 32;
    const vals = d.flatMap((p) => [p.open, p.close]).filter((v): v is number => v != null);
    let min = Math.min(...vals);
    let max = Math.max(...vals);
    if (min === max) { min -= 1; max += 1; }
    const pad = (max - min) * 0.15;
    min -= pad; max += pad;
    const iw = W - L - R, ih = H - T - B;
    const x = (i: number) => (d.length === 1 ? L + iw / 2 : L + (i * iw) / (d.length - 1));
    const y = (v: number) => T + ih - ((v - min) / (max - min)) * ih;

    const open: Pt[] = d.map((p, i) => ({ x: x(i), y: y(p.open), v: p.open, label: p.label }));
    const closeAll: (Pt | null)[] = d.map((p, i) =>
      p.close == null ? null : { x: x(i), y: y(p.close), v: p.close, label: p.label });
    const close = closeAll.filter((p): p is Pt => p !== null);

    const line = (pts: (Pt | null)[]) => {
      let s = '', pen = false;
      for (const p of pts) {
        if (!p) { pen = false; continue; }
        s += `${pen ? 'L' : 'M'}${p.x.toFixed(1)} ${p.y.toFixed(1)} `;
        pen = true;
      }
      return s.trim();
    };
    const last = open[open.length - 1];
    const area = `${line(open)} L${last.x.toFixed(1)} ${H - B} L${open[0].x.toFixed(1)} ${H - B} Z`;
    const grid = Array.from({ length: 5 }, (_, i) => {
      const v = min + ((max - min) * i) / 4;
      return { y: y(v), label: Math.round(v).toString() };
    });
    const step = Math.ceil(d.length / 7);
    const xLabels = open.map((p, i) => ({ x: p.x, label: p.label, i })).filter((t) => t.i % step === 0);

    return { open, close, openPath: line(open), closePath: close.length ? line(closeAll) : '', area, grid, xLabels };
  });
}