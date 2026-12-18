import { DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { errMsg } from '../../core/api.util';
import { ToastService } from '../../core/toast.service';
import { DataTable } from '../../shared/data-table';
import { Field, FormModal } from '../../shared/form-modal';
import { PayModal } from '../payment/pay-modal';

@Component({
  selector: 'app-billing',
  imports: [DecimalPipe, DataTable, FormModal, PayModal],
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
          actionLabel="Mark paid" [actionVisible]="canMarkPaid" (action)="markPaid($event)"
          action2Label="Pay online" [action2Visible]="canPay" (action2)="payOnline($event)" />
      </div>
    </section>

    @if (paying(); as p) {
      <app-pay-modal [billId]="p.id" [amountHint]="p.amount"
        (completed)="load()" (closed)="paying.set(null)" />
    }

    @if (creating()) {
      <app-form-modal title="Create bill" submitLabel="Create" [fields]="fields" [busy]="busy()"
        (save)="create($event)" (closed)="creating.set(false)" />
    }
  `,
})
export class Billing implements OnInit {
  private api = inject(ApiService);
  private toast = inject(ToastService);
  auth = inject(AuthService);

  rows = signal<any[]>([]);
  creating = signal(false);
  busy = signal(false);

  unpaid = computed(() => this.rows().filter((b) => String(b.status).toUpperCase() === 'UNPAID').length);
  total = computed(() => this.rows().reduce((s, b) => s + Number(b.totalAmount ?? b.amount ?? 0), 0));
  paying = signal<{ id: number; amount: number | null } | null>(null);
  canPay = (r: any) => String(r.status).toUpperCase() === 'UNPAID';
  // manual override stays for staff only
  canMarkPaid = (r: any) => this.canPay(r) && this.auth.canEdit;

  // Matches backend CreateBillRequest. sellerId decides whose wallet is credited when the trader pays.
  fields: Field[] = [
    { key: 'lotId', label: 'Lot ID', type: 'number', required: true },
    { key: 'traderId', label: 'Trader (buyer) user ID', type: 'number', required: true },
    { key: 'sellerId', label: 'Seller (owner) user ID', type: 'number', required: true, placeholder: 'Wallet of this seller is credited' },
    { key: 'totalAmount', label: 'Amount (Rs)', type: 'number', required: true },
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

  payOnline(r: any) {
    const amount = Number(r.totalAmount ?? r.amount);
    this.paying.set({ id: Number(r.billId ?? r.id), amount: Number.isFinite(amount) ? amount : null });
  }

  markPaid(r: any) {
    this.api.setBillStatus(r.billId ?? r.id, 'PAID').subscribe({
      next: () => { this.toast.ok('Marked as paid'); this.load(); },
      error: (e) => this.toast.err(errMsg(e)),
    });
  }
}