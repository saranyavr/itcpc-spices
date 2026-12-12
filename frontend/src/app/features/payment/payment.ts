import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';
import { errMsg } from '../../core/api.util';
import { SellerWallet, Withdrawal } from '../../core/models';
import { ToastService } from '../../core/toast.service';

@Component({
  selector: 'app-payment',
  imports: [FormsModule, DecimalPipe, DatePipe],
  template: `
    <section class="page payment-page">
      <div class="page-head">
        <div><h1>My Wallet</h1><p>Manage your seller balance and withdrawal requests</p></div>
        <button class="btn btn-ghost" (click)="refresh()" [disabled]="loading()"><span class="ms">refresh</span> Refresh</button>
      </div>

      <div class="wallet-hero card">
        <div class="wallet-copy"><span class="wallet-label"><span class="ms">account_balance_wallet</span> Available balance</span>
          <div class="wallet-amount">₹ {{ (wallet()?.availableBalance ?? 0) | number:'1.2-2' }}</div>
          <small>Only confirmed seller proceeds should be credited to this wallet.</small>
        </div>
        <div class="wallet-mark"><span class="ms">savings</span></div>
      </div>

      <div class="payment-columns">
        <div class="card withdraw-card">
          <div class="card-head"><h3>Withdraw money</h3><span class="badge green">Seller wallet</span></div>
          <p class="muted small">Enter the amount you want to withdraw. Your available balance will be reserved when the request is accepted.</p>
          <label class="field amount-field"><span>Withdrawal amount (₹)</span>
            <input class="input amount-input" type="number" min="1" step="0.01" placeholder="Enter amount" [(ngModel)]="amount" />
          </label>
          @if (formError()) { <p class="form-error">{{ formError() }}</p> }
          <button class="btn btn-primary withdraw-btn" (click)="withdraw()" [disabled]="busy() || !amount || amount <= 0">
            @if (busy()) { <span class="spinner"></span>Submitting... } @else { <span class="ms">south_west</span> Request withdrawal }
          </button>
          <p class="hint">Payout completion depends on payment-provider processing and webhook confirmation.</p>
        </div>

        <div class="card info-card">
          <div class="card-head"><h3>How it works</h3><span class="ms info-icon">info</span></div>
          <div class="step"><span>1</span><div><b>Request</b><small>Submit the amount from your available wallet balance.</small></div></div>
          <div class="step"><span>2</span><div><b>Processing</b><small>The payout request is processed by the payment service.</small></div></div>
          <div class="step"><span>3</span><div><b>Confirmation</b><small>Webhook confirmation updates the withdrawal status.</small></div></div>
        </div>
      </div>

      <div class="card history-card">
        <div class="card-head"><div><h3>Withdrawal history</h3><small class="muted">Your latest withdrawal requests</small></div><span class="badge blue">{{ history().length }} requests</span></div>
        <div class="table-wrap">
          <table class="table">
            <thead><tr><th>Request ID</th><th>Reference</th><th>Amount</th><th>Status</th><th>Requested on</th></tr></thead>
            <tbody>
              @for (item of history(); track item.id) {
                <tr><td>#{{ item.id }}</td><td>{{ item.referenceId || '—' }}</td><td class="amount-cell">₹ {{ item.amount | number:'1.2-2' }}</td>
                  <td><span class="badge" [class.green]="item.status === 'SUCCESS'" [class.amber]="item.status === 'PENDING' || item.status === 'PROCESSING'" [class.red]="item.status === 'FAILED'">{{ item.status }}</span></td>
                  <td>{{ item.createdAt | date:'dd MMM yyyy, hh:mm a' }}</td></tr>
              } @empty {
                <tr><td colspan="5"><div class="empty"><span class="ms">payments</span><p>No withdrawal requests yet.</p></div></td></tr>
              }
            </tbody>
          </table>
        </div>
      </div>
    </section>
  `,
  styles: [`
    .wallet-hero{display:flex;justify-content:space-between;align-items:center;min-height:190px;padding:30px 34px;color:#fff;border:0;background:radial-gradient(circle at 85% 15%,rgba(232,168,37,.32),transparent 35%),linear-gradient(125deg,#103626,#1f8a5b)}
    .wallet-label{display:flex;align-items:center;gap:9px;font-weight:700;opacity:.9}.wallet-label .ms{font-size:20px}.wallet-amount{font-size:clamp(32px,5vw,48px);font-weight:800;letter-spacing:-1px;margin:10px 0}.wallet-copy small{opacity:.75}.wallet-mark{width:88px;height:88px;border-radius:24px;background:rgba(255,255,255,.14);display:grid;place-items:center}.wallet-mark .ms{font-size:48px}
    .payment-columns{display:grid;grid-template-columns:1.2fr 1fr;gap:16px}.withdraw-card,.info-card{min-width:0}.amount-field{margin:22px 0 14px}.amount-input{max-width:360px;font-size:18px;font-weight:700}.withdraw-btn{min-width:220px}.hint{margin:12px 0 0}.info-icon{color:var(--info)}.step{display:flex;gap:12px;align-items:flex-start;padding:13px 0;border-bottom:1px solid var(--line)}.step:last-child{border:0}.step>span{width:28px;height:28px;display:grid;place-items:center;border-radius:50%;background:var(--brand-50);color:var(--brand);font-weight:800;flex:none}.step b,.step small{display:block}.step small{color:var(--muted);margin-top:3px;line-height:1.5}.history-card .card-head{margin-bottom:12px}.amount-cell{font-weight:800}.table td{vertical-align:middle}
    @media(max-width:760px){.payment-columns{grid-template-columns:1fr}.wallet-hero{padding:24px}.wallet-mark{width:64px;height:64px}.wallet-mark .ms{font-size:36px}}
  `],
})
export class Payment implements OnInit {
  private api = inject(ApiService);
  private toast = inject(ToastService);
  wallet = signal<SellerWallet | null>(null);
  history = signal<Withdrawal[]>([]);
  amount: number | null = null;
  busy = signal(false);
  loading = signal(false);
  formError = signal('');

  ngOnInit() { this.refresh(); }

  refresh() {
    this.loading.set(true);
    let pending = 2;
    const done = () => { pending--; if (pending === 0) this.loading.set(false); };
    this.api.sellerWallet().subscribe({
      next: (data) => { this.wallet.set(data); done(); },
      error: (e) => { this.toast.err(errMsg(e, 'Could not load wallet')); done(); },
    });
    this.api.myWithdrawals().subscribe({
      next: (data) => { this.history.set(data ?? []); done(); },
      error: (e) => { this.toast.err(errMsg(e, 'Could not load withdrawal history')); done(); },
    });
  }

  withdraw() {
    this.formError.set('');
    const value = Number(this.amount);
    if (!Number.isFinite(value) || value < 1) { this.formError.set('Minimum withdrawal amount is ₹1.'); return; }
    if (value > Number(this.wallet()?.availableBalance ?? 0)) { this.formError.set('Insufficient wallet balance.'); return; }
    this.busy.set(true);
    this.api.requestWithdrawal(value).subscribe({
      next: () => { this.busy.set(false); this.amount = null; this.toast.ok('Withdrawal request submitted'); this.refresh(); },
      error: (e) => { this.busy.set(false); this.toast.err(errMsg(e, 'Could not submit withdrawal')); },
    });
  }
}
