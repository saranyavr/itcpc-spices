import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiService } from '../../core/api.service';
import { addDays, isoDate, safe } from '../../core/api.util';
import { AuthService } from '../../core/auth.service';
import { AppNotification, Auction, PriceEntry } from '../../core/models';
import { ChartPoint, LineChart } from '../../shared/line-chart';

@Component({
  selector: 'app-dashboard',
  imports: [DecimalPipe, DatePipe, RouterLink, LineChart],
  template: `
    <section class="page">
      <div class="page-head">
        <div>
          <h1>{{ greeting() }} 👋</h1>
          <p>Here is how the market looks today.</p>
        </div>
        <div class="actions">
          <a routerLink="/pricing" class="btn btn-primary"><span class="ms">sell</span>Market prices</a>
          <a routerLink="/auctions" class="btn btn-ghost"><span class="ms">gavel</span>Auctions</a>
        </div>
      </div>

      @if (loading()) {
        <div class="grid-stats"><div class="skeleton"></div><div class="skeleton"></div><div class="skeleton"></div><div class="skeleton"></div></div>
      } @else {
        <div class="grid-stats">
          <div class="card hero-price">
            <small>Latest open price (per kg)</small>
            <div class="big">{{ latest() ? 'Rs ' + (latest()!.openPrice | number: '1.0-2') : '—' }}</div>
            @if (change() !== null) {
              <span class="chip"><span class="ms" style="font-size:16px">{{ change()! >= 0 ? 'trending_up' : 'trending_down' }}</span>
                {{ change()! >= 0 ? '+' : '' }}{{ change() | number: '1.0-2' }} by close</span>
            } @else if (latest()) {
              <span class="chip">Close price pending</span>
            }
          </div>
          <div class="card stat">
            <div class="bubble green"><span class="ms">gavel</span></div>
            <div><small>Live / scheduled auctions</small><b>{{ activeAuctions() }}</b></div>
          </div>
          <div class="card stat">
            <div class="bubble gold"><span class="ms">inventory_2</span></div>
            <div><small>Stock lots</small><b>{{ lots().length }}</b></div>
          </div>
          <div class="card stat">
            <div class="bubble blue"><span class="ms">notifications</span></div>
            <div><small>Recent alerts</small><b>{{ notes().length }}</b></div>
          </div>
        </div>

        <div class="cols-2">
          <div class="card">
            <div class="card-head"><h3>Price trend (14 days)</h3></div>
            <app-line-chart [data]="points()" />
          </div>
          <div class="card">
            <div class="card-head"><h3>Latest alerts</h3><a routerLink="/notifications" class="btn btn-sm btn-ghost">View all</a></div>
            @for (n of notes().slice(0, 5); track n.id) {
              <div class="alert-item">
                <div class="bubble" [class.green]="n.type === 'PRICE_OPEN'" [class.gold]="n.type !== 'PRICE_OPEN'">
                  <span class="ms">{{ n.type === 'PRICE_OPEN' ? 'trending_up' : 'event_available' }}</span>
                </div>
                <div><p>{{ n.message }}</p><small>{{ n.createdAt | date: 'dd MMM, hh:mm a' }}</small></div>
              </div>
            } @empty {
              <div class="empty"><span class="ms">notifications_off</span><p>No alerts yet</p></div>
            }
          </div>
        </div>
      }
    </section>
  `,
})
export class Dashboard implements OnInit {
  private api = inject(ApiService);
  private auth = inject(AuthService);

  loading = signal(true);
  prices = signal<PriceEntry[]>([]);
  latest = signal<PriceEntry | null>(null);
  auctions = signal<Auction[]>([]);
  lots = signal<any[]>([]);
  notes = signal<AppNotification[]>([]);

  greeting = computed(() => {
    const h = new Date().getHours();
    return h < 12 ? 'Good morning' : h < 17 ? 'Good afternoon' : 'Good evening';
  });
  change = computed(() => {
    const l = this.latest();
    return l && l.closePrice != null ? l.closePrice - l.openPrice : null;
  });
  activeAuctions = computed(() => this.auctions().filter((a) => a.status === 'LIVE' || a.status === 'SCHEDULED').length);
  points = computed<ChartPoint[]>(() =>
    this.prices().map((p) => ({
      label: new Date(p.priceDate + 'T00:00:00').toLocaleDateString('en-IN', { day: '2-digit', month: 'short' }),
      open: p.openPrice,
      close: p.closePrice,
    })));

  ngOnInit() {
    const today = new Date();
    forkJoin({
      prices: safe(this.api.prices(isoDate(addDays(today, -13)), isoDate(today)), [] as PriceEntry[]),
      latest: safe(this.api.latestPrice(), null as PriceEntry | null),
      auctions: safe(this.api.auctions(), [] as Auction[]),
      lots: safe(this.api.inventory(), [] as any[]),
      notes: safe(this.api.notifications(), [] as AppNotification[]),
    }).subscribe((r) => {
      this.prices.set(r.prices);
      this.latest.set(r.latest);
      this.auctions.set(r.auctions);
      this.lots.set(r.lots);
      this.notes.set(r.notes);
      this.loading.set(false);
    });
  }
}