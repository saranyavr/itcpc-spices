import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { errMsg } from '../../core/api.util';
import { PayoutAccount, Wallet, WalletTransaction, Withdrawal } from '../../core/models';
import { ToastService } from '../../core/toast.service';
import { Field, FormModal } from '../../shared/form-modal';
import { WalletLedger } from './wallet-ledger';
import { WithdrawalsTable } from './withdrawals-table';

const PAGE_SIZE = 20;

/** Seller (OWNER) view: own balance, bank / UPI, automatic cash-out and ledger. */
@Component({
  selector: 'app-my-wallet',
  imports: [DecimalPipe, DatePipe, WalletLedger, WithdrawalsTable, FormModal],
  template: `
    <section class="page">
      <div class="page-head">
        <div><h1>Wallet</h1><p>Money from your paid bills. Withdraw any time, it goes straight to your bank</p></div>
        <button class="btn btn-ghost" (click)="load()"><span class="ms">refresh</span>Refresh</button>
      </div>

      <div class="grid-stats">
        <div class="card stat">
          <div class="bubble" [class.green]="!owes()" [class.red]="owes()"><span class="ms">account_balance_wallet</span></div>
          <div>
            <small>Available balance</small>
            <b>Rs {{ balance() | number: '1.2-2' }}</b>
          </div>
        </div>
        <div class="card stat">
          <div class="bubble blue"><span class="ms">update</span></div>
          <div>
            <small>Last activity</small>
            <b style="font-size:15px">{{ wallet()?.updatedAt ? (wallet()!.updatedAt | date: 'dd MMM, hh:mm a') : '—' }}</b>
          </div>
        </div>
        <div class="card stat">
          <div class="bubble blue"><span class="ms">badge</span></div>
          <div>
            <small>Your seller ID (use this in bills)</small>
            <b>{{ auth.userId ?? '—' }}</b>
          </div>
        </div>
      </div>

      @if (owes()) {
        <div class="card" style="border-left:4px solid var(--danger)">
          <b>Negative balance</b>
          <p class="muted" style="margin-top:4px">
            A payment was refunded after the money was paid out to you. The amount will be adjusted in your next withdrawal.
          </p>
        </div>
      }

      <div class="card">
        <div class="row-between" style="margin-bottom:12px">
          <div>
            <h3>Withdraw money</h3>
            @if (account()?.configured) {
              <small class="muted">
                To {{ account()!.accountHolder }} · {{ account()!.destination }}
              </small>
            } @else {
              <small class="muted">Add your bank account or UPI id to start withdrawing</small>
            }
          </div>
          <div style="display:flex;gap:8px;flex-wrap:wrap">
            <button class="btn btn-ghost" (click)="editAccount('BANK')"><span class="ms">account_balance</span>{{ account()?.configured ? 'Change bank' : 'Add bank account' }}</button>
            <button class="btn btn-ghost" (click)="editAccount('UPI')"><span class="ms">qr_code_2</span>{{ account()?.configured ? 'Change UPI' : 'Add UPI id' }}</button>
            <button class="btn btn-primary" [disabled]="!canWithdraw()" (click)="withdrawing.set(true)">
              <span class="ms">send_money</span>Withdraw
            </button>
          </div>
        </div>
        @if (account() && !account()!.payoutsEnabled) {
          <p class="muted">Automatic withdrawals are not switched on yet. Please contact the admin.</p>
        } @else if (account()?.configured && balance() * 100 < (account()?.minWithdrawalPaise ?? 0)) {
          <p class="muted">Minimum withdrawal is Rs {{ (account()?.minWithdrawalPaise ?? 0) / 100 | number: '1.0-0' }}.</p>
        }
      </div>

      <div class="card">
        <h3 style="margin-bottom:12px">Withdrawals</h3>
        <app-withdrawals-table [rows]="withdrawals()" />
      </div>

      <div class="card">
        <h3 style="margin-bottom:12px">Transactions</h3>
        <app-wallet-ledger [rows]="rows()" [page]="page()" [hasMore]="hasMore()" (pageChange)="goTo($event)" />
      </div>
    </section>

    @if (editing(); as m) {
      <app-form-modal [title]="m === 'BANK' ? 'Bank account' : 'UPI id'" submitLabel="Save"
        [fields]="m === 'BANK' ? bankFields : upiFields" [busy]="busy()"
        hint="Withdrawals will be sent here. Check the details carefully."
        (save)="saveAccount(m, $event)" (closed)="editing.set(null)" />
    }

    @if (withdrawing()) {
      <app-form-modal title="Withdraw money" submitLabel="Withdraw" [fields]="withdrawFields" [busy]="busy()"
        [hint]="'Available Rs ' + balance().toFixed(2) + '. Sent to ' + (account()?.destination ?? '')"
        (save)="withdraw($event)" (closed)="withdrawing.set(false)" />
    }
  `,
})
export class MyWallet implements OnInit {
  auth = inject(AuthService);
  private api = inject(ApiService);
  private toast = inject(ToastService);

  wallet = signal<Wallet | null>(null);
  account = signal<PayoutAccount | null>(null);
  rows = signal<WalletTransaction[]>([]);
  withdrawals = signal<Withdrawal[]>([]);
  page = signal(0);
  hasMore = signal(false);
  editing = signal<'BANK' | 'UPI' | null>(null);
  withdrawing = signal(false);
  busy = signal(false);

  balance = computed(() => (this.wallet()?.balancePaise ?? 0) / 100);
  owes = computed(() => (this.wallet()?.balancePaise ?? 0) < 0);
  canWithdraw = computed(() => {
    const a = this.account();
    return !!a && a.configured && a.payoutsEnabled && (this.wallet()?.balancePaise ?? 0) >= a.minWithdrawalPaise;
  });

  bankFields: Field[] = [
    { key: 'accountHolder', label: 'Name on the account', type: 'text', required: true },
    { key: 'accountNumber', label: 'Account number', type: 'text', required: true },
    { key: 'ifsc', label: 'IFSC code', type: 'text', required: true, placeholder: 'HDFC0001234' },
  ];
  upiFields: Field[] = [
    { key: 'accountHolder', label: 'Name', type: 'text', required: true },
    { key: 'upiId', label: 'UPI id', type: 'text', required: true, placeholder: 'name@bank' },
  ];
  withdrawFields: Field[] = [{ key: 'amount', label: 'Amount (Rs)', type: 'number', required: true }];

  ngOnInit() { this.load(); }

  load() {
    this.api.myWallet().subscribe({
      next: (w) => this.wallet.set(w),
      error: (e) => this.toast.err(errMsg(e, 'Could not load wallet')),
    });
    this.api.payoutAccount().subscribe({
      next: (a) => this.account.set(a),
      error: (e) => this.toast.err(errMsg(e, 'Could not load payout account')),
    });
    this.api.myWithdrawals().subscribe({
      next: (r) => this.withdrawals.set(r),
      error: (e) => this.toast.err(errMsg(e, 'Could not load withdrawals')),
    });
    this.goTo(this.page());
  }

  goTo(p: number) {
    this.api.myWalletTransactions(p, PAGE_SIZE).subscribe({
      next: (r) => { this.rows.set(r); this.page.set(p); this.hasMore.set(r.length === PAGE_SIZE); },
      error: (e) => this.toast.err(errMsg(e, 'Could not load transactions')),
    });
  }

  editAccount(method: 'BANK' | 'UPI') { this.editing.set(method); }

  saveAccount(method: 'BANK' | 'UPI', v: Record<string, any>) {
    this.busy.set(true);
    this.api.savePayoutAccount({ method, ...v } as any).subscribe({
      next: (a) => {
        this.busy.set(false);
        this.editing.set(null);
        this.account.set(a);
        this.toast.ok('Payout account saved');
      },
      error: (e) => { this.busy.set(false); this.toast.err(errMsg(e, 'Could not save account')); },
    });
  }

  withdraw(v: Record<string, any>) {
    const amountPaise = Math.round(Number(v['amount']) * 100);
    if (!(amountPaise > 0)) { this.toast.err('Enter an amount greater than zero'); return; }
    if (amountPaise > (this.wallet()?.balancePaise ?? 0)) { this.toast.err('Amount is more than your balance'); return; }
    this.busy.set(true);
    this.api.withdraw(amountPaise).subscribe({
      next: (w) => {
        this.busy.set(false);
        this.withdrawing.set(false);
        this.toast.ok(w.status === 'PROCESSED' ? 'Money sent to your account' : 'Withdrawal started, money is on the way');
        this.load();
      },
      error: (e) => { this.busy.set(false); this.toast.err(errMsg(e, 'Could not start withdrawal')); this.load(); },
    });
  }
}
