package com.itcpc.spices.billing.service;

import com.itcpc.spices.billing.entity.Bill;
import com.itcpc.spices.billing.entity.BillStatus;
import com.itcpc.spices.billing.repository.BillRepository;
import com.itcpc.spices.common.exception.ResourceNotFoundException;
import com.itcpc.spices.payment.BillLookup;
import com.itcpc.spices.payment.PayableBill;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Lets the payment module read what a bill costs, without payment knowing about billing internals. */
@Component
public class BillPaymentLookup implements BillLookup {

    private final BillRepository billRepository;

    public BillPaymentLookup(BillRepository billRepository) {
        this.billRepository = billRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PayableBill getPayableBill(Long billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found: " + billId));

        return new PayableBill(
                bill.getId(),
                bill.getTraderId(),
                bill.getSellerId(),
                toPaise(bill.getTotalAmount()),
                bill.getStatus() == BillStatus.PAID);
    }

    static long toPaise(BigDecimal rupees) {
        if (rupees == null || rupees.signum() <= 0) {
            throw new IllegalArgumentException("Bill amount must be greater than zero");
        }
        return rupees.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact();
    }
}
