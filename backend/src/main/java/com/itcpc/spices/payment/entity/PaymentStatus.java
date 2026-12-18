package com.itcpc.spices.payment.entity;

public enum PaymentStatus {
    CREATED,
    PENDING,
    PAID,
    FAILED,
    /** Money was captured but the bill was already paid by another payment. Needs a refund. */
    REFUND_REQUIRED,
    REFUNDED
}
