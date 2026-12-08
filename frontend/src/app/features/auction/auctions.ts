import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ApiService } from '../../core/api.service';
import { badgeClass, errMsg } from '../../core/api.util';
import { AuthService } from '../../core/auth.service';
import { Auction } from '../../core/models';
import { ToastService } from '../../core/toast.service';
import { Field, FormModal } from '../../shared/form-modal';

@Component({
  selector: 'app-auctions',
  imports: [DatePipe, DecimalPipe, FormModal],
  template: `
    <section class="page">
      <div class="page-head">
        <div><h1>Auctions</h1><p>Lots going under the hammer</p></div>
        @if (auth.canEdit) {
          <button class="btn btn-primary" (click)="creating.set(true)"><span class="ms">add</span>New auction</button>
        }
      </div>

      <div class="chips">
        @for (f of filters; track f) {
          <button class="pill" [class.on]="filter() === f" (click)="filter.set(f)">{{ f }}</button>
        }
      </div>

      <div class="cards-grid">
        @for (a of shown(); track a.auctionId) {
          <div class="card auction">
            <div class="row-between">
              <span class="lot-pill"><span class="ms">inventory_2</span>Lot #{{ a.lotId }}</span>
              <span class="badge {{ cls(a.status) }}">{{ a.status }}</span>
            </div>
            <div class="price-row">
              <div><small>Starting price</small><b>Rs {{ a.startingPrice | number: '1.2-2' }}</b></div>
              <div><small>Highest bid</small>
                @if (a.currentHighestBid != null) { <b class="hi">Rs {{ a.currentHighestBid | number: '1.2-2' }}</b> } @else { <b class="muted">No bids</b> }
              </div>
            </div>
            <div class="muted small">
              <span class="ms" style="font-size:16px">schedule</span>
              {{ a.startTime | date: 'dd MMM, hh:mm a' }} → {{ a.endTime | date: 'dd MMM, hh:mm a' }}
            </div>
            @if (auth.canEdit && (a.status === 'SCHEDULED' || a.status === 'LIVE')) {
              <button class="btn btn-danger btn-sm" style="align-self:flex-start" (click)="cancel(a)">Cancel auction</button>
            }
          </div>
        } @empty {
          <div class="card" style="grid-column:1/-1"><div class="empty"><span class="ms">gavel</span><p>No auctions here</p></div></div>
        }
      </div>
    </section>

    @if (creating()) {
      <app-form-modal title="Create auction" submitLabel="Create" [fields]="fields" [busy]="busy()"
        hint="Lot ID must be an existing lot from Inventory."
        (save)="create($event)" (closed)="creating.set(false)" />
    }
  `,
})
export class Auctions implements OnInit {
  private api = inject(ApiService);
  private toast = inject(ToastService);
  auth = inject(AuthService);

  cls = badgeClass;
  filters = ['ALL', 'SCHEDULED', 'LIVE', 'COMPLETED', 'CANCELLED'];
  filter = signal('ALL');
  list = signal<Auction[]>([]);
  creating = signal(false);
  busy = signal(false);

  shown = computed(() => this.list().filter((a) => this.filter() === 'ALL' || a.status === this.filter()));

  fields: Field[] = [
    { key: 'lotId', label: 'Lot ID', type: 'number', required: true },
    { key: 'startingPrice', label: 'Starting price (Rs/kg)', type: 'number', required: true },
    { key: 'startTime', label: 'Start time', type: 'datetime-local', required: true },
    { key: 'endTime', label: 'End time', type: 'datetime-local', required: true },
  ];

  ngOnInit() { this.load(); }

  load() {
    this.api.auctions().subscribe({
      next: (l) => this.list.set(l),
      error: (e) => this.toast.err(errMsg(e, 'Could not load auctions')),
    });
  }

  create(v: Record<string, any>) {
    this.busy.set(true);
    this.api.createAuction({ ...v, auctioneerId: this.auth.userId }).subscribe({
      next: () => { this.busy.set(false); this.creating.set(false); this.toast.ok('Auction created'); this.load(); },
      error: (e) => { this.busy.set(false); this.toast.err(errMsg(e, 'Could not create auction')); },
    });
  }

  cancel(a: Auction) {
    if (!confirm(`Cancel auction for lot #${a.lotId}?`)) return;
    this.api.cancelAuction(a.auctionId).subscribe({
      next: () => { this.toast.ok('Auction cancelled'); this.load(); },
      error: (e) => this.toast.err(errMsg(e)),
    });
  }
}