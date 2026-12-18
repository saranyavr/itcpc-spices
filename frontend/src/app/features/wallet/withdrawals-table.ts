import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, input } from '@angular/core';
import { badgeClass } from '../../core/api.util';
import { Withdrawal } from '../../core/models';

/** Withdrawal history, shared by the seller and the admin wallet screens. */
@Component({
  selector: 'app-withdrawals-table',
  imports: [DatePipe, DecimalPipe],
  template: `
    @if (rows().length) {
      <div class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              <th>Date</th>
              @if (showSeller()) { <th>Seller</th> }
              <th>To</th><th>Status</th><th class="right">Amount</th>
            </tr>
          </thead>
          <tbody>
            @for (w of rows(); track w.id) {
              <tr>
                <td>{{ w.createdAt | date: 'dd MMM yyyy, hh:mm a' }}<br /><small class="muted">#{{ w.id }}</small></td>
                @if (showSeller()) { <td>{{ sellerName()(w.sellerId) }}</td> }
                <td>{{ w.destination }}</td>
                <td>
                  <span class="badge {{ cls(w.status) }}">{{ label(w.status) }}</span>
                  @if (w.utr) { <br /><small class="muted">UTR {{ w.utr }}</small> }
                  @if (w.failureReason) { <br /><small class="muted">{{ w.failureReason }}</small> }
                </td>
                <td class="right"><b>Rs {{ w.amountPaise / 100 | number: '1.2-2' }}</b></td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    } @else {
      <div class="empty"><span class="ms">send_money</span><p>{{ emptyText() }}</p></div>
    }
  `,
})
export class WithdrawalsTable {
  rows = input<Withdrawal[]>([]);
  showSeller = input(false);
  sellerName = input<(id: number) => string>((id) => '#' + id);
  emptyText = input('No withdrawals yet');
  cls = badgeClass;

  label(status: string) {
    return status === 'PROCESSING' ? 'On the way' : status === 'PROCESSED' ? 'Paid' : status.charAt(0) + status.slice(1).toLowerCase();
  }
}
