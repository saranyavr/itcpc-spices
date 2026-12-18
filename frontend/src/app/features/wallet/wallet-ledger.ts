import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { WalletTransaction } from '../../core/models';

const LABELS: Record<string, string> = {
  PAYMENT_CREDIT: 'Payment received',
  REFUND_REVERSAL: 'Refund reversed',
  PAYOUT: 'Payout',
  WITHDRAWAL: 'Withdrawal',
  WITHDRAWAL_REVERSAL: 'Withdrawal returned',
};

/** Ledger table shared by the seller wallet and the admin wallet screens. Amounts come in paise. */
@Component({
  selector: 'app-wallet-ledger',
  imports: [DatePipe, DecimalPipe],
  template: `
    @if (rows().length) {
      <div class="table-wrap">
        <table class="table">
          <thead>
            <tr><th>Date</th><th>Type</th><th>Details</th><th class="right">Amount</th><th class="right">Balance</th></tr>
          </thead>
          <tbody>
            @for (t of rows(); track t.id) {
              <tr>
                <td>{{ t.createdAt | date: 'dd MMM yyyy, hh:mm a' }}</td>
                <td><span class="badge {{ badge(t.type) }}">{{ label(t.type) }}</span></td>
                <td>
                  {{ t.description ?? '—' }}
                  @if (t.paymentId) { <br /><small class="muted">Payment #{{ t.paymentId }}</small> }
                </td>
                <td class="right" [style.color]="t.amountPaise < 0 ? 'var(--danger)' : 'var(--brand-600)'">
                  <b>{{ t.amountPaise < 0 ? '-' : '+' }}Rs {{ abs(t.amountPaise) / 100 | number: '1.2-2' }}</b>
                </td>
                <td class="right">Rs {{ t.balanceAfterPaise / 100 | number: '1.2-2' }}</td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    } @else {
      <div class="empty"><span class="ms">account_balance_wallet</span><p>{{ emptyText() }}</p></div>
    }

    @if (page() > 0 || hasMore()) {
      <div class="row-between" style="margin-top:14px">
        <button class="btn btn-sm btn-ghost" [disabled]="page() === 0" (click)="pageChange.emit(page() - 1)">
          <span class="ms">chevron_left</span>Newer
        </button>
        <small class="muted">Page {{ page() + 1 }}</small>
        <button class="btn btn-sm btn-ghost" [disabled]="!hasMore()" (click)="pageChange.emit(page() + 1)">
          Older<span class="ms">chevron_right</span>
        </button>
      </div>
    }
  `,
})
export class WalletLedger {
  rows = input<WalletTransaction[]>([]);
  page = input(0);
  hasMore = input(false);
  emptyText = input('No wallet activity yet');
  pageChange = output<number>();

  abs = Math.abs;
  label = (t: string) => LABELS[t] ?? t;
  badge = (t: string) => (t === 'PAYMENT_CREDIT' || t === 'WITHDRAWAL_REVERSAL' ? 'green' : t === 'REFUND_REVERSAL' ? 'red' : 'blue');
}
