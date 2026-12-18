import { Observable, catchError, of } from 'rxjs';

/** Handles both {success,data} wrapped and plain responses. */
export function unwrap<T>(res: any): T {
  return res && typeof res === 'object' && 'success' in res && 'data' in res ? (res.data as T) : (res as T);
}

export function safe<T>(o: Observable<T>, fallback: T): Observable<T> {
  return o.pipe(catchError(() => of(fallback)));
}

export function errMsg(e: any, fallback = 'Something went wrong'): string {
  if (e?.status === 0) return 'Cannot reach the server. Is the backend running?';
  if (e?.status === 403) return e?.error?.message || 'You do not have permission for this action';
  return e?.error?.message || fallback;
}

export function isoDate(d: Date): string {
  const p = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`;
}

export function addDays(d: Date, n: number): Date {
  const x = new Date(d);
  x.setDate(x.getDate() + n);
  return x;
}

export function badgeClass(v: unknown): string {
  const s = String(v ?? '').toUpperCase();
  if (['ACTIVE', 'LIVE', 'PAID', 'COMPLETED', 'AVAILABLE', 'PRICE_OPEN', 'APPROVED', 'IN_STOCK', 'PROCESSED'].includes(s)) return 'green';
  if (['SCHEDULED', 'PENDING', 'UNPAID', 'PARTIAL', 'LOW_STOCK', 'RESERVED', 'PROCESSING'].includes(s)) return 'amber';
  if (['CANCELLED', 'BLOCKED', 'FAILED', 'OUT_OF_STOCK', 'REJECTED', 'REVERSED'].includes(s)) return 'red';
  if (['PRICE_CLOSE', 'DAILY', 'WEEKLY', 'MONTHLY'].includes(s)) return 'blue';
  return 'gray';
}