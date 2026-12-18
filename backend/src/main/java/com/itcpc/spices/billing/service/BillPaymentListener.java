package com.itcpc.spices.billing.service;

import com.itcpc.spices.billing.entity.BillStatus;
import com.itcpc.spices.billing.repository.BillRepository;
import com.itcpc.spices.payment.PaymentCompletedEvent;
import com.itcpc.spices.payment.PaymentRefundedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Keeps the bill status in sync with payments. Plain @EventListener on purpose: it runs inside the
 * payment transaction, so "payment PAID" and "bill PAID" are saved together or not at all.
 */
@Component
public class BillPaymentListener {

    private static final Logger log = LoggerFactory.getLogger(BillPaymentListener.class);

    private final BillRepository billRepository;

    public BillPaymentListener(BillRepository billRepository) {
        this.billRepository = billRepository;
    }

    @EventListener
    @Transactional
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        billRepository.findById(event.billId()).ifPresentOrElse(bill -> {
            if (bill.getStatus() != BillStatus.PAID) {
                bill.setStatus(BillStatus.PAID);
                billRepository.save(bill);
                log.info("Bill {} marked PAID by payment {}", bill.getId(), event.paymentId());
            }
        }, () -> log.error("Payment {} completed for missing bill {}", event.paymentId(), event.billId()));
    }

    @EventListener
    @Transactional
    public void onPaymentRefunded(PaymentRefundedEvent event) {
        if (!event.billWasPaidByThisPayment()) {
            return; // a duplicate payment was refunded; the bill stays paid
        }
        billRepository.findById(event.billId()).ifPresent(bill -> {
            if (bill.getStatus() != BillStatus.UNPAID) {
                bill.setStatus(BillStatus.UNPAID);
                billRepository.save(bill);
                log.info("Bill {} re-opened after refund of payment {}", bill.getId(), event.paymentId());
            }
        });
    }
}
