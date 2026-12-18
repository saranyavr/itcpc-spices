import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { API_URL } from './api.config';
import { unwrap } from './api.util';

export interface InitiatePaymentResponse {
  paymentId: number;
  gatewayOrderId: string;
  amountPaise: number;
  currency: string;
  keyId: string;
}

export interface VerifyPaymentRequest {
  gatewayOrderId: string;
  gatewayPaymentId: string;
  signature: string;
}

export interface VerifyPaymentResponse {
  paymentId: number;
  status: string;
}

export interface CheckoutResult {
  gatewayOrderId: string;
  gatewayPaymentId: string;
  signature: string;
}

declare global {
  interface Window {
    Razorpay?: any;
  }
}

const CHECKOUT_SRC = 'https://checkout.razorpay.com/v1/checkout.js';

@Injectable({ providedIn: 'root' })
export class PaymentService {
  private http = inject(HttpClient);
  private scriptPromise: Promise<void> | null = null;

  /** Server reads the amount from the bill. The client only sends the bill id. */
  initiate(billId: number): Observable<InitiatePaymentResponse> {
    return this.http
      .post<any>(`${API_URL}/payments/initiate`, { billId })
      .pipe(map((r) => unwrap<InitiatePaymentResponse>(r)));
  }

  verify(body: VerifyPaymentRequest): Observable<VerifyPaymentResponse> {
    return this.http
      .post<any>(`${API_URL}/payments/verify`, body)
      .pipe(map((r) => unwrap<VerifyPaymentResponse>(r)));
  }

  /** Loads Razorpay checkout.js once. */
  loadCheckout(): Promise<void> {
    if (window.Razorpay) return Promise.resolve();
    if (this.scriptPromise) return this.scriptPromise;
    this.scriptPromise = new Promise<void>((resolve, reject) => {
      const s = document.createElement('script');
      s.src = CHECKOUT_SRC;
      s.async = true;
      s.onload = () => resolve();
      s.onerror = () => {
        this.scriptPromise = null;
        reject(new Error('Could not load the payment window. Check your internet connection.'));
      };
      document.head.appendChild(s);
    });
    return this.scriptPromise;
  }

  /**
   * Opens the Razorpay window (UPI, card, netbanking).
   * Resolves when the customer pays, rejects if they close it or the payment fails.
   */
  openCheckout(order: InitiatePaymentResponse, description: string, email?: string): Promise<CheckoutResult> {
    return new Promise((resolve, reject) => {
      const rzp = new window.Razorpay({
        key: order.keyId,
        order_id: order.gatewayOrderId,
        amount: order.amountPaise,
        currency: order.currency,
        name: 'ITCPC Spices',
        description,
        prefill: email ? { email } : undefined,
        theme: { color: '#1f8a5b' },
        handler: (res: any) =>
          resolve({
            gatewayOrderId: res.razorpay_order_id,
            gatewayPaymentId: res.razorpay_payment_id,
            signature: res.razorpay_signature,
          }),
        modal: { ondismiss: () => reject(new Error('Payment window closed before paying.')) },
      });
      rzp.on('payment.failed', (res: any) =>
        reject(new Error(res?.error?.description || 'Payment failed. Please try again.')),
      );
      rzp.open();
    });
  }
}
