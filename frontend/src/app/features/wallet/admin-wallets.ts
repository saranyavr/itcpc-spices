import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { ApiService } from '../../core/api.service';
import { errMsg } from '../../core/api.util';
import { AppUser, Wallet, WalletTransaction, Withdrawal } from '../../core/models';
import { ToastService } from '../../core/toast.service';
import { Field, FormModal } from '../../shared/form-modal';
import { WalletLedger } from './wallet-ledger';
import { WithdrawalsTable } from './withdrawals-table';

const PAGE_SIZE = 20;

/** Admin view: every seller's balance, their ledger, and recording a payout. */
@Component({
  selector: 'app-admin-wallets',
  imports: [DecimalPipe, DatePipe, WalletLedger, WithdrawalsTable, FormModal],
  template: `
    <section class="page">
      <div class="page-head">
        <div><h1>Seller Wallets</h1><p>Balances of all sellers and payouts to them</p></div>
        <button class="btn btn-ghost" (click)="loadSellers(); loadWithdrawals()"><span class="ms">refresh</span>Refresh</button>
      </div>

      <div class="grid-stats">
        <div class="card stat"><div class="bubble green"><span class="ms">group</span></div><div><small>Sellers</small><b>{{ sellers().length }}</b></div></div>
        <div class="card stat"><div class="bubble gold"><span class="ms">account_balance_wallet</span></div><div><small>Total owed to sellers</small><b>Rs {{ totalOwed() | number: '1.2-2' }}</b></div></div>
      </div>

      <div class="card">
        @if (sellers().length) {
          <div class="table-wrap">
            <table class="table">
              <thead><tr><th>Seller</th><th>Email</th><th class="right">Balance</th><th></th></tr></thead>
              <tbody>
                @for (s of sellers(); track s.userId) {
                  <tr [style.background]="selected()?.userId === s.userId ? 'var(--brand-50)' : null">
                    <td><b>{{ s.fullName }}</b><br /><small class="muted">{{ s.username }} · #{{ s.userId }}</small></td>
                    <td>{{ s.email }}</td>
                    <td class="right"><b>Rs {{ (balances()[s.userId] ?? 0) / 100 | number: '1.2-2' }}</b></td>
                    <td class="right">
                      <button class="btn btn-sm btn-primary" (click)="open(s)"><span class="ms">receipt_long</span>View</button>
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        } @else {
          <div class="empty"><span class="ms">group</span><p>No active sellers yet</p></div>
        }
      </div>

      <div class="card">
        <h3 style="margin-bottom:4px">Recent withdrawals</h3>
        <p class="muted" style="margin-bottom:12px">Sellers cash out themselves and the money is sent automatically. This list is for watching only.</p>
        <app-withdrawals-table [rows]="withdrawals()" [showSeller]="true" [sellerName]="nameOf" />
      </div>

      @if (selected(); as s) {
        <div class="card">
          <div class="row-between" style="margin-bottom:12px">
            <div>
              <h3>{{ s.fullName }}</h3>
              <small class="muted">
                Balance <b>Rs {{ (wallet()?.balancePaise ?? 0) / 100 | number: '1.2-2' }}</b>
                @if (wallet()?.updatedAt) { · updated {{ wallet()!.updatedAt | date: 'dd MMM, hh:mm a' }} }
              </small>
            </div>
            <button class="btn btn-primary" [disabled]="(wallet()?.balancePaise ?? 0) <= 0" (click)="paying.set(true)">
              <span class="ms">send_money</span>Record manual payout
            </button>
          </div>
          @if ((wallet()?.balancePaise ?? 0) < 0) {
            <p class="form-error">This seller owes money: a payment was refunded after it was paid out.</p>
          }
          <app-wallet-ledger [rows]="rows()" [page]="page()" [hasMore]="hasMore()" (pageChange)="goTo($event)" />
        </div>
      }
    </section>

    @if (paying()) {
      <app-form-modal title="Record manual payout" submitLabel="Record payout" [fields]="payoutFields" [busy]="busy()"
        hint="Only for payouts done outside the app. Sellers normally withdraw by themselves. Do the bank transfer first, then record it here. The same reference is never recorded twice."
        (save)="payout($event)" (closed)="paying.set(false)" />
    }
  `,
})
export class AdminWallets implements OnInit {
  private api = inject(ApiService);
  private toast = inject(ToastService);

  sellers = signal<AppUser[]>([]);
  balances = signal<Record<number, number>>({});
  selected = signal<AppUser | null>(null);
  wallet = signal<Wallet | null>(null);
  rows = signal<WalletTransaction[]>([]);
  withdrawals = signal<Withdrawal[]>([]);
  nameOf = (id: number) => this.sellers().find((s) => s.userId === id)?.fullName ?? '#' + id;
  page = signal(0);
  hasMore = signal(false);
  paying = signal(false);
  busy = signal(false);

  totalOwed = computed(() => Object.values(this.balances()).reduce((s, b) => s + Math.max(b, 0), 0) / 100);

  payoutFields: Field[] = [
    { key: 'amount', label: 'Amount (Rs)', type: 'number', required: true },
    { key: 'reference', label: 'Bank reference (UTR)', type: 'text', required: true },
    { key: 'note', label: 'Note', type: 'textarea', placeholder: 'Optional' },
  ];

  ngOnInit() { this.loadSellers(); this.loadWithdrawals(); }

  loadWithdrawals() {
    this.api.allWithdrawals().subscribe({
      next: (r) => this.withdrawals.set(r),
      error: (e) => this.toast.err(errMsg(e, 'Could not load withdrawals')),
    });
  }

  loadSellers() {
    this.api.users('ACTIVE').subscribe({
      next: (users) => {
        const sellers = users.filter((u) => u.role === 'OWNER' || (u.role === 'TRADER' && (u.traderType === 'SELLER' || u.traderType === 'BOTH')));
        this.sellers.set(sellers);
        if (!sellers.length) return;
        forkJoin(
          sellers.map((s) => this.api.sellerWallet(s.userId).pipe(catchError(() => of(null)))),
        ).subscribe((ws) => {
          const map: Record<number, number> = {};
          sellers.forEach((s, i) => (map[s.userId] = ws[i]?.balancePaise ?? 0));
          this.balances.set(map);
        });
        const cur = this.selected();
        if (cur) this.open(cur);
      },
      error: (e) => this.toast.err(errMsg(e, 'Could not load sellers')),
    });
  }

  open(s: AppUser) {
    this.selected.set(s);
    this.page.set(0);
    this.api.sellerWallet(s.userId).subscribe({
      next: (w) => {
        this.wallet.set(w);
        this.balances.update((b) => ({ ...b, [s.userId]: w.balancePaise }));
      },
      error: (e) => this.toast.err(errMsg(e, 'Could not load wallet')),
    });
    this.goTo(0);
  }

  goTo(p: number) {
    const s = this.selected();
    if (!s) return;
    this.api.sellerWalletTransactions(s.userId, p, PAGE_SIZE).subscribe({
      next: (r) => { this.rows.set(r); this.page.set(p); this.hasMore.set(r.length === PAGE_SIZE); },
      error: (e) => this.toast.err(errMsg(e, 'Could not load transactions')),
    });
  }

  payout(v: Record<string, any>) {
    const s = this.selected();
    if (!s) return;
    const amountPaise = Math.round(Number(v['amount']) * 100);
    if (!(amountPaise > 0)) { this.toast.err('Enter an amount greater than zero'); return; }
    const balance = this.wallet()?.balancePaise ?? 0;
    if (amountPaise > balance) { this.toast.err('Amount is more than the wallet balance'); return; }
    this.busy.set(true);
    this.api.recordPayout(s.userId, { amountPaise, reference: String(v['reference']).trim(), note: v['note'] }).subscribe({
      next: (w) => {
        this.busy.set(false);
        this.paying.set(false);
        this.wallet.set(w);
        this.balances.update((b) => ({ ...b, [s.userId]: w.balancePaise }));
        this.toast.ok('Payout recorded');
        this.goTo(0);
      },
      error: (e) => { this.busy.set(false); this.toast.err(errMsg(e, 'Could not record payout')); },
    });
  }
}
