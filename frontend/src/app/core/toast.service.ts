import { Injectable, signal } from '@angular/core';

export interface Toast { id: number; kind: 'ok' | 'err'; text: string; }

@Injectable({ providedIn: 'root' })
export class ToastService {
  toasts = signal<Toast[]>([]);
  private n = 0;

  ok(text: string) { this.push('ok', text); }
  err(text: string) { this.push('err', text); }

  private push(kind: 'ok' | 'err', text: string) {
    const id = ++this.n;
    this.toasts.update((l) => [...l, { id, kind, text }]);
    setTimeout(() => this.toasts.update((l) => l.filter((t) => t.id !== id)), 3500);
  }
}