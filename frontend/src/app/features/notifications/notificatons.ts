import { DatePipe } from '@angular/common';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { interval, startWith, switchMap } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { safe } from '../../core/api.util';
import { AppNotification } from '../../core/models';

@Component({
  selector: 'app-notifications',
  imports: [DatePipe],
  template: `
    <section class="page">
      <div class="page-head">
        <div><h1>Alerts</h1><p>Price updates and market activity (auto refresh every 30s)</p></div>
      </div>
      <div class="card">
        @for (n of list(); track n.id) {
          <div class="alert-item">
            <div class="bubble" [class.green]="n.type === 'PRICE_OPEN' || n.type === 'WALLET_CREDITED' || n.type === 'WITHDRAWAL_SUCCESS'" [class.red]="n.type === 'WITHDRAWAL_FAILED'" [class.gold]="n.type === 'PRICE_CLOSE' || n.type === 'WITHDRAWAL_REQUESTED'">
              <span class="ms">{{ iconFor(n.type) }}</span>
            </div>
            <div style="flex:1">
              <p>{{ n.message }}</p>
              <small>{{ n.createdAt | date: 'dd MMM yyyy, hh:mm a' }}</small>
            </div>
            <span class="badge" [class.green]="n.type === 'PRICE_OPEN' || n.type === 'WALLET_CREDITED' || n.type === 'WITHDRAWAL_SUCCESS'" [class.red]="n.type === 'WITHDRAWAL_FAILED'" [class.blue]="n.type === 'PRICE_CLOSE' || n.type === 'WITHDRAWAL_REQUESTED'">
              {{ labelFor(n.type) }}
            </span>
          </div>
        } @empty {
          <div class="empty"><span class="ms">notifications_off</span><p>No alerts yet. Publish a price to see one here.</p></div>
        }
      </div>
    </section>
  `,
})
export class Notifications {
  private api = inject(ApiService);
  list = signal<AppNotification[]>([]);

  iconFor(type: string) {
    const icons: Record<string, string> = { PRICE_OPEN: 'trending_up', PRICE_CLOSE: 'event_available', WALLET_CREDITED: 'account_balance_wallet', WITHDRAWAL_REQUESTED: 'hourglass_top', WITHDRAWAL_SUCCESS: 'check_circle', WITHDRAWAL_FAILED: 'error' };
    return icons[type] ?? 'notifications';
  }

  labelFor(type: string) {
    const labels: Record<string, string> = { PRICE_OPEN: 'PRICE OPEN', PRICE_CLOSE: 'PRICE CLOSE', WALLET_CREDITED: 'WALLET CREDITED', WITHDRAWAL_REQUESTED: 'WITHDRAWAL REQUESTED', WITHDRAWAL_SUCCESS: 'WITHDRAWAL SUCCESS', WITHDRAWAL_FAILED: 'WITHDRAWAL FAILED' };
    return labels[type] ?? type.replaceAll('_', ' ');
  }

  constructor() {
    interval(30000)
      .pipe(
        startWith(0),
        switchMap(() => safe(this.api.notifications(), [] as AppNotification[])),
        takeUntilDestroyed(inject(DestroyRef)),
      )
      .subscribe((l) => this.list.set(l));
  }
}