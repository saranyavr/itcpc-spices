package com.itcpc.spices.payment;

/** Published inside the payment transaction when a payment is captured and the bill is settled. */
public record PaymentCompletedEvent(
        Long paymentId,
        Long billId,
        Long sellerId,
        Long amountPaise
) {}
