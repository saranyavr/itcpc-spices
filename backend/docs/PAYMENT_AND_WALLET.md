# Payment + Seller Wallet

## Flow
1. Trader: `POST /api/payments/initiate {billId}` -> amount is read from the bill on the server, Razorpay order created (or the open one reused).
2. Frontend opens Razorpay Checkout with `gatewayOrderId` + `keyId`.
3. Trader: `POST /api/payments/verify {gatewayOrderId, gatewayPaymentId, signature}`. The webhook does the same job, whichever arrives first wins (row lock), the other is a no-op.
4. On PAID, in ONE transaction: payment PAID -> bill PAID -> seller wallet credited.
5. Admin: `POST /api/payments/{id}/refund` -> Razorpay refund, bill re-opened, seller credit reversed.

## Endpoints
| Method | Path | Role |
|---|---|---|
| POST | /api/payments/initiate | TRADER (own bills), ADMIN |
| POST | /api/payments/verify | TRADER (own), ADMIN |
| GET | /api/payments/{id} , /api/payments/bill/{billId} | TRADER (own), ADMIN |
| POST | /api/payments/{id}/refund | ADMIN |
| POST | /api/payments/webhook | public, Razorpay signature |
| GET | /api/wallet/me , /api/wallet/me/transactions?page=&size= | seller (OWNER, or TRADER of type SELLER/BOTH) |
| GET | /api/wallet/seller/{sellerId} , .../transactions | ADMIN |
| POST | /api/wallet/seller/{sellerId}/payouts `{amountPaise, reference, note}` | ADMIN |

`POST /api/billing` now accepts optional `sellerId`. Bills without a seller are paid normally but the wallet is NOT credited (error is logged).
`PATCH /api/billing/{id}/status` is now ADMIN only.

## Razorpay dashboard
* Webhook URL: `https://<your-host>/api/payments/webhook` (public HTTPS; use ngrok locally)
* Secret = `payment.gateway.webhook-secret`
* Events: `payment.captured`, `payment.failed`, `order.paid`, `refund.processed`
* Settings -> Payment capture: Automatic

## Config (docker / prod)
`RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET`, `RAZORPAY_WEBHOOK_SECRET` (see `.env.example`). Local: `application-local.yml`.

## Wallet rules
* Amounts are in paise. Ledger (`wallet_transaction`) is append-only; `reference_key` is UNIQUE so credits/payouts can never be applied twice.
* Payout = admin records a bank transfer already done outside the app. Cannot exceed balance.
* A refund after a payout can make the balance negative (seller owes the money).
* No commission / gateway fee is deducted: the seller is credited the full bill amount.
