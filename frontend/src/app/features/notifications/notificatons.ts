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
            <div class="bubble" [class.green]="n.type === 'PRICE_OPEN'" [class.gold]="n.type !== 'PRICE_OPEN'">
              <span class="ms">{{ n.type === 'PRICE_OPEN' ? 'trending_up' : 'event_available' }}</span>
            </div>
            <div style="flex:1">
              <p>{{ n.message }}</p>
              <small>{{ n.createdAt | date: 'dd MMM yyyy, hh:mm a' }}</small>
            </div>
            <span class="badge" [class.green]="n.type === 'PRICE_OPEN'" [class.blue]="n.type !== 'PRICE_OPEN'">
              {{ n.type === 'PRICE_OPEN' ? 'OPEN' : 'CLOSE' }}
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