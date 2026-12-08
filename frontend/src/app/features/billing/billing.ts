import { DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ApiService } from '../../core/api.service';
import { errMsg } from '../../core/api.util';
import { ToastService } from '../../core/toast.service';
import { DataTable } from '../../shared/data-table';
import { Field, FormModal } from '../../shared/form-modal';

@Component({
  selector: 'app-billing',
  imports: [DecimalPipe, DataTable, FormModal],
  template: `
    <section class="page">
      <div class="page-head">
        <div><h1>Billing</h1><p>Invoices for sold lots</p></div>
        <button class="btn btn-primary" (click)="creating.set(true)"><span class="ms">add</span>New bill</button>
      </div>

      <div class="grid-stats">
        <div class="card stat"><div class="bubble green"><span class="ms">receipt_long</span></div><div><small>Total bills</small><b>{{ rows().length }}</b></div></div>
        <div class="card stat"><div class="bubble gold"><span class="ms">pending_actions</span></div><div><small>Unpaid</small><b>{{ unpaid() }}</b></div></div>
        <div class="card stat"><div class="bubble blue"><span class="ms">payments</span></div><div><small>Total amount</small><b>Rs {{ total() | number: '1.0-2' }}</b></div></div>
      </div>

      <div class="card">
        <app-data-table [rows]="rows()" emptyText="No bills yet"
          actionLabel="Mark paid" [actionVisible]="canPay" (action)="markPaid($event)" />
      </div>
    </section>

    @if (creating()) {
      <app-form-modal title="Create bill" submitLabel="Create" [fields]="fields" [busy]="busy()"
        (save)="create($event)" (closed)="creating.set(false)" />
    }
  `,
})
export class Billing implements OnInit {
  private api = inject(ApiService);
  private toast = inject(ToastService);

  rows = signal<any[]>([]);
  creating = signal(false);
  busy = signal(false);

  unpaid = computed(() => this.rows().filter((b) => String(b.status).toUpperCase() === 'UNPAID').length);
  total = computed(() => this.rows().reduce((s, b) => s + Number(b.totalAmount ?? b.amount ?? 0), 0));
  canPay = (r: any) => String(r.status).toUpperCase() === 'UNPAID';

  // TODO: match these keys with Swagger -> CreateBillRequest
  fields: Field[] = [
    { key: 'auctionId', label: 'Auction ID', type: 'number', required: true },
    { key: 'buyerId', label: 'Buyer (user) ID', type: 'number', required: true },
    { key: 'amount', label: 'Amount (Rs)', type: 'number', required: true },
  ];

  ngOnInit() { this.load(); }

  load() {
    this.api.bills().subscribe({
      next: (r) => this.rows.set(r),
      error: (e) => this.toast.err(errMsg(e, 'Could not load bills')),
    });
  }

  create(v: Record<string, any>) {
    this.busy.set(true);
    this.api.createBill(v).subscribe({
      next: () => { this.busy.set(false); this.creating.set(false); this.toast.ok('Bill created'); this.load(); },
      error: (e) => { this.busy.set(false); this.toast.err(errMsg(e, 'Could not create bill')); },
    });
  }

  markPaid(r: any) {
    this.api.setBillStatus(r.billId ?? r.id, 'PAID').subscribe({
      next: () => { this.toast.ok('Marked as paid'); this.load(); },
      error: (e) => this.toast.err(errMsg(e)),
    });
  }
}