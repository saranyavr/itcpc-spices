import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';
import { addDays, errMsg, isoDate } from '../../core/api.util';
import { AuthService } from '../../core/auth.service';
import { PriceEntry } from '../../core/models';
import { ToastService } from '../../core/toast.service';
import { ChartPoint, LineChart } from '../../shared/line-chart';

@Component({
  selector: 'app-pricing',
  imports: [FormsModule, DecimalPipe, DatePipe, LineChart],
  template: `
    <section class="page">
      <div class="page-head">
        <div><h1>Market Prices</h1><p>Daily open and close price per kg</p></div>
        <div class="actions form-inline">
          <label class="field"><span>From</span><input class="input" type="date" [(ngModel)]="from" /></label>
          <label class="field"><span>To</span><input class="input" type="date" [(ngModel)]="to" /></label>
          <button class="btn btn-ghost" (click)="load()"><span class="ms">filter_alt</span>Apply</button>
        </div>
      </div>

      @if (stats(); as s) {
        <div class="grid-stats">
          <div class="card stat"><div class="bubble green"><span class="ms">sell</span></div><div><small>Latest open</small><b>Rs {{ s.latest.openPrice | number: '1.0-2' }}</b></div></div>
          <div class="card stat"><div class="bubble blue"><span class="ms">functions</span></div><div><small>Average open</small><b>Rs {{ s.avg | number: '1.0-2' }}</b></div></div>
          <div class="card stat"><div class="bubble gold"><span class="ms">arrow_upward</span></div><div><small>Highest</small><b>Rs {{ s.high | number: '1.0-2' }}</b></div></div>
          <div class="card stat"><div class="bubble red"><span class="ms">arrow_downward</span></div><div><small>Lowest</small><b>Rs {{ s.low | number: '1.0-2' }}</b></div></div>
        </div>
      }

      @if (auth.canEdit) {
        <div class="card">
          <div class="card-head"><h3>Publish open price</h3></div>
          <div class="form-inline">
            <label class="field"><span>Date</span><input class="input" type="date" [(ngModel)]="form.priceDate" /></label>
            <label class="field"><span>Open price (Rs/kg)</span><input class="input" type="number" min="0" [(ngModel)]="form.openPrice" placeholder="e.g. 2500" /></label>
            <button class="btn btn-primary" [disabled]="saving()" (click)="publish()">
              @if (saving()) { <span class="spinner"></span> } @else { <span class="ms">add</span> }
              Publish
            </button>
          </div>
        </div>
      }

      <div class="card">
        <div class="card-head"><h3>Price chart</h3></div>
        <app-line-chart [data]="points()" />
      </div>

      <div class="card">
        <div class="card-head"><h3>Price history</h3></div>
        @if (tableRows().length) {
          <div class="table-wrap">
            <table class="table">
              <thead><tr><th>Date</th><th class="right">Open</th><th class="right">Close</th><th class="right">Change</th>@if (auth.canEdit) {<th></th>}</tr></thead>
              <tbody>
                @for (p of tableRows(); track p.id) {
                  <tr>
                    <td>{{ p.priceDate | date: 'dd MMM yyyy' }}</td>
                    <td class="right">Rs {{ p.openPrice | number: '1.2-2' }}</td>
                    <td class="right">{{ p.closePrice != null ? 'Rs ' + (p.closePrice | number: '1.2-2') : '—' }}</td>
                    <td class="right">
                      @if (p.closePrice != null) {
                        <span [class.pos]="p.closePrice >= p.openPrice" [class.neg]="p.closePrice < p.openPrice">
                          {{ p.closePrice >= p.openPrice ? '+' : '' }}{{ p.closePrice - p.openPrice | number: '1.2-2' }}
                        </span>
                      } @else { <span class="badge amber">PENDING</span> }
                    </td>
                    @if (auth.canEdit) {
                      <td class="right">
                        @if (p.closePrice == null) {
                          <button class="btn btn-sm btn-ghost" (click)="openClose(p)">Set close</button>
                        }
                      </td>
                    }
                  </tr>
                }
              </tbody>
            </table>
          </div>
        } @else {
          <div class="empty"><span class="ms">sell</span><p>No prices in this range</p></div>
        }
      </div>
    </section>

    @if (closing(); as c) {
      <div class="modal-back" (click)="closing.set(null)">
        <div class="modal" (click)="$event.stopPropagation()">
          <div class="modal-head"><h3>Close price for {{ c.priceDate | date: 'dd MMM yyyy' }}</h3>
            <button class="icon-btn" (click)="closing.set(null)"><span class="ms">close</span></button></div>
          <p class="hint">Open price was Rs {{ c.openPrice | number: '1.2-2' }}</p>
          <label class="field"><span>Close price (Rs/kg)</span>
            <input class="input" type="number" min="0" [(ngModel)]="closeValue" (keyup.enter)="saveClose()" /></label>
          <div class="modal-foot">
            <button class="btn btn-ghost" (click)="closing.set(null)">Cancel</button>
            <button class="btn btn-primary" [disabled]="saving()" (click)="saveClose()">Save close price</button>
          </div>
        </div>
      </div>
    }
  `,
})
export class Pricing implements OnInit {
  private api = inject(ApiService);
  private toast = inject(ToastService);
  auth = inject(AuthService);

  from = isoDate(addDays(new Date(), -29));
  to = isoDate(new Date());
  rows = signal<PriceEntry[]>([]);
  saving = signal(false);
  closing = signal<PriceEntry | null>(null);
  closeValue: number | null = null;
  form = { priceDate: isoDate(new Date()), openPrice: null as number | null };

  tableRows = computed(() => [...this.rows()].reverse());
  points = computed<ChartPoint[]>(() =>
    this.rows().map((p) => ({
      label: new Date(p.priceDate + 'T00:00:00').toLocaleDateString('en-IN', { day: '2-digit', month: 'short' }),
      open: p.openPrice,
      close: p.closePrice,
    })));
  stats = computed(() => {
    const r = this.rows();
    if (!r.length) return null;
    const opens = r.map((x) => x.openPrice);
    return {
      latest: r[r.length - 1],
      avg: opens.reduce((a, b) => a + b, 0) / opens.length,
      high: Math.max(...opens),
      low: Math.min(...opens),
    };
  });

  ngOnInit() { this.load(); }

  load() {
    this.api.prices(this.from, this.to).subscribe({
      next: (r) => this.rows.set(r),
      error: (e) => this.toast.err(errMsg(e, 'Could not load prices')),
    });
  }

  publish() {
    if (!this.form.openPrice || this.form.openPrice <= 0) { this.toast.err('Enter a valid open price'); return; }
    this.saving.set(true);
    this.api.createPrice({ priceDate: this.form.priceDate, openPrice: this.form.openPrice }).subscribe({
      next: () => {
        this.saving.set(false);
        this.form.openPrice = null;
        this.toast.ok('Open price published');
        this.load();
      },
      error: (e) => { this.saving.set(false); this.toast.err(errMsg(e)); },
    });
  }

  openClose(p: PriceEntry) { this.closeValue = null; this.closing.set(p); }

  saveClose() {
    const p = this.closing();
    if (!p || !this.closeValue || this.closeValue <= 0) { this.toast.err('Enter a valid close price'); return; }
    this.saving.set(true);
    this.api.closePrice(p.priceDate, this.closeValue).subscribe({
      next: () => {
        this.saving.set(false);
        this.closing.set(null);
        this.toast.ok('Close price saved');
        this.load();
      },
      error: (e) => { this.saving.set(false); this.toast.err(errMsg(e)); },
    });
  }
}