package com.itcpc.spices.wallet.service;

import com.itcpc.spices.payment.PaymentCompletedEvent;
import com.itcpc.spices.payment.PaymentRefundedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Credits / reverses the seller wallet when payments change. Runs inside the payment transaction:
 * "payment PAID", "bill PAID" and "seller credited" are saved together or not at all. If this fails,
 * the whole payment rolls back and Razorpay's webhook retry will try again.
 */
@Component
public class WalletPaymentListener {

    private static final Logger log = LoggerFactory.getLogger(WalletPaymentListener.class);

    private final WalletService walletService;

    public WalletPaymentListener(WalletService walletService) {
        this.walletService = walletService;
    }

    @EventListener
    @Transactional
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        if (event.sellerId() == null) {
            log.error("Payment {} for bill {} has no seller: wallet NOT credited. Set bill.seller_id and credit manually.",
                    event.paymentId(), event.billId());
            return;
        }
        walletService.creditFromPayment(event.sellerId(), event.paymentId(), event.billId(), event.amountPaise());
    }

    @EventListener
    @Transactional
    public void onPaymentRefunded(PaymentRefundedEvent event) {
        if (!event.billWasPaidByThisPayment() || event.sellerId() == null) {
            return; // duplicate payments never credited the seller
        }
        walletService.reverseForRefund(event.sellerId(), event.paymentId(), event.billId(), event.amountPaise());
    }
}
