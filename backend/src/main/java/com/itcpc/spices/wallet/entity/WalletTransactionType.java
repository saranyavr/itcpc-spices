package com.itcpc.spices.wallet.entity;

public enum WalletTransactionType {
    /** Trader paid a bill: money added to the seller's wallet. */
    PAYMENT_CREDIT,
    /** Payment was refunded: the earlier credit is taken back. */
    REFUND_REVERSAL,
    /** Admin paid the seller out (bank transfer) and recorded it here. */
    PAYOUT,
    /** Seller cashed out: money leaves the wallet and goes to their bank / UPI automatically. */
    WITHDRAWAL,
    /** The automatic payout failed or bounced: the money is put back in the wallet. */
    WITHDRAWAL_REVERSAL
}
