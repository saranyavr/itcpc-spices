package com.itcpc.spices.billing.service;

import com.itcpc.spices.billing.entity.Bill;
import com.itcpc.spices.billing.entity.BillStatus;
import com.itcpc.spices.billing.repository.BillRepository;
import com.itcpc.spices.common.exception.ResourceNotFoundException;
import com.itcpc.spices.payment.PayableBill;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BillPaymentLookupTest {

    @Mock private BillRepository billRepository;
    @InjectMocks private BillPaymentLookup lookup;

    private static Bill bill(String amount, BillStatus status) {
        Bill bill = new Bill();
        bill.setId(1L);
        bill.setTraderId(7L);
        bill.setSellerId(9L);
        bill.setTotalAmount(new BigDecimal(amount));
        bill.setStatus(status);
        return bill;
    }

    @Test
    void convertsRupeesToPaiseAndExposesOwners() {
        when(billRepository.findById(1L)).thenReturn(Optional.of(bill("125.50", BillStatus.UNPAID)));

        PayableBill result = lookup.getPayableBill(1L);

        assertEquals(12550L, result.amountPaise());
        assertEquals(7L, result.traderId());
        assertEquals(9L, result.sellerId());
        assertFalse(result.paid());
    }

    @Test
    void paidBillIsReportedAsPaid() {
        when(billRepository.findById(1L)).thenReturn(Optional.of(bill("10.00", BillStatus.PAID)));

        assertTrue(lookup.getPayableBill(1L).paid());
    }

    @Test
    void missingBillIsNotFound() {
        when(billRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> lookup.getPayableBill(2L));
    }

    @Test
    void roundsToWholePaise() {
        assertEquals(1L, BillPaymentLookup.toPaise(new BigDecimal("0.005")));
        assertEquals(100000000L, BillPaymentLookup.toPaise(new BigDecimal("1000000.00")));
    }

    @Test
    void zeroOrNegativeAmountIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> BillPaymentLookup.toPaise(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> BillPaymentLookup.toPaise(new BigDecimal("-5")));
    }
}
