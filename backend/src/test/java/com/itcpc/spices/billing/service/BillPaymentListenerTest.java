package com.itcpc.spices.billing.service;

import com.itcpc.spices.billing.entity.Bill;
import com.itcpc.spices.billing.entity.BillStatus;
import com.itcpc.spices.billing.repository.BillRepository;
import com.itcpc.spices.payment.PaymentCompletedEvent;
import com.itcpc.spices.payment.PaymentRefundedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BillPaymentListenerTest {

    @Mock private BillRepository billRepository;
    @InjectMocks private BillPaymentListener listener;

    private static Bill bill(BillStatus status) {
        Bill bill = new Bill();
        bill.setId(3L);
        bill.setStatus(status);
        return bill;
    }

    @Test
    void completedPaymentMarksBillPaid() {
        Bill bill = bill(BillStatus.UNPAID);
        when(billRepository.findById(3L)).thenReturn(Optional.of(bill));

        listener.onPaymentCompleted(new PaymentCompletedEvent(10L, 3L, 5L, 50000L));

        assertEquals(BillStatus.PAID, bill.getStatus());
        verify(billRepository).save(bill);
    }

    @Test
    void refundOfTheSettlingPaymentReopensTheBill() {
        Bill bill = bill(BillStatus.PAID);
        when(billRepository.findById(3L)).thenReturn(Optional.of(bill));

        listener.onPaymentRefunded(new PaymentRefundedEvent(10L, 3L, 5L, 50000L, true));

        assertEquals(BillStatus.UNPAID, bill.getStatus());
        verify(billRepository).save(bill);
    }

    @Test
    void refundOfADuplicatePaymentLeavesTheBillPaid() {
        listener.onPaymentRefunded(new PaymentRefundedEvent(11L, 3L, 5L, 50000L, false));

        verify(billRepository, never()).findById(any());
    }
}
