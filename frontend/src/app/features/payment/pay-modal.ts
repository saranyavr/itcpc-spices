import { DecimalPipe } from '@angular/common';
import { Component, inject, input, output, signal } from '@angular/core';
import { AuthService } from '../../core/auth.service';
import { errMsg } from '../../core/api.util';
import { PaymentService } from '../../core/payment.service';

type Phase = 'ready' | 'working' | 'paid' | 'failed';

@Component({
  selector: 'app-pay-modal',
  imports: [DecimalPipe],
  template: `
    <div class="modal-back" (click)="close()">
      <div class="modal" (click)="$event.stopPropagation()" role="dialog" aria-modal="true">
        <div class="modal-head">
          <h3>Pay bill #{{ billId() }}</h3>
          <button class="icon-btn" (click)="close()" aria-label="Close"><span class="ms">close</span></button>
        </div>

        @switch (phase()) {
          @case ('ready') {
            <p class="hint">
              You will pay with UPI, card or netbanking in a secure Razorpay window.
              The amount is taken from the bill on the server.
            </p>
            @if (amountHint() !== null) {
              <div class="card stat">
                <div class="bubble green"><span class="ms">payments</span></div>
                <div><small>Bill amount</small><b>Rs {{ amountHint() | number: '1.2-2' }}</b></div>
              </div>
            }
          }
          @case ('working') {
            <div class="empty">
              <span class="spinner" style="border-color: var(--line); border-top-color: var(--brand); width: 34px; height: 34px; display: inline-block"></span>
              <p>{{ step() }}</p>
            </div>
          }
          @case ('paid') {
            <div class="empty">
              <span class="ms pos" style="opacity: 1">check_circle</span>
              <p><b>Payment received</b></p>
              <p class="hint">Rs {{ paidAmount() | number: '1.2-2' }} paid for bill #{{ billId() }}.</p>
            </div>
          }
          @case ('failed') {
            <div class="empty">
              <span class="ms neg" style="opacity: 1">error</span>
              <p><b>Payment not completed</b></p>
              <p class="form-error">{{ error() }}</p>
            </div>
          }
        }

        <div class="modal-foot">
          @switch (phase()) {
            @case ('ready') {
              <button class="btn btn-ghost" (click)="close()">Cancel</button>
              <button class="btn btn-primary" (click)="pay()"><span class="ms">lock</span>Pay now</button>
            }
            @case ('failed') {
              <button class="btn btn-ghost" (click)="close()">Close</button>
              <button class="btn btn-primary" (click)="pay()">Try again</button>
            }
            @case ('paid') {
              <button class="btn btn-primary" (click)="close()">Done</button>
            }
          }
        </div>
      </div>
    </div>
  `,
})
export class PayModal {
  private payments = inject(PaymentService);
  private auth = inject(AuthService);

  billId = input.required<number>();
  amountHint = input<number | null>(null);
  closed = output<void>();
  completed = output<void>();

  phase = signal<Phase>('ready');
  step = signal('');
  error = signal('');
  paidAmount = signal(0);

  close() {
    if (this.phase() === 'working') return;
    if (this.phase() === 'paid') this.completed.emit();
    this.closed.emit();
  }

  async pay() {
    this.phase.set('working');
    this.error.set('');
    try {
      this.step.set('Creating your payment…');
      const order = await firstValue(this.payments.initiate(this.billId()));

      this.step.set('Opening payment window…');
      await this.payments.loadCheckout();
      const result = await this.payments.openCheckout(order, `Bill #${this.billId()}`, this.auth.email);

      this.step.set('Confirming your payment…');
      const verified = await firstValue(this.payments.verify(result));
      if (verified.status === 'PAID') {
        this.paidAmount.set(order.amountPaise / 100);
        this.phase.set('paid');
      } else {
        this.error.set('We could not confirm this payment. If money was deducted it will be refunded.');
        this.phase.set('failed');
      }
    } catch (e: any) {
      this.error.set(e instanceof Error ? e.message : errMsg(e, 'Could not start the payment'));
      this.phase.set('failed');
    }
  }
}

function firstValue<T>(o: import('rxjs').Observable<T>): Promise<T> {
  return new Promise((resolve, reject) => o.subscribe({ next: resolve, error: reject }));
}
