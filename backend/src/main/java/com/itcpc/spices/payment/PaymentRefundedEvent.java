package com.itcpc.spices.payment;

/**
 * @param billWasPaidByThisPayment true when this payment was the one that settled the bill,
 *                                 so the bill must be re-opened and the seller's credit reversed.
 *                                 False for duplicate payments (they never credited anyone).
 */
public record PaymentRefundedEvent(
        Long paymentId,
        Long billId,
        Long sellerId,
        Long amountPaise,
        boolean billWasPaidByThisPayment
) {}
