package com.itcpc.spices.wallet.entity;

public enum WithdrawalStatus {
    /** Wallet debited, bank transfer not handed to the gateway yet (retried automatically). */
    PENDING,
    /** Gateway accepted it, money is on the way. */
    PROCESSING,
    /** Money reached the seller. */
    PROCESSED,
    /** Gateway refused it. The money was put back in the wallet. */
    FAILED,
    /** Bank sent the money back. It was put back in the wallet. */
    REVERSED
}
