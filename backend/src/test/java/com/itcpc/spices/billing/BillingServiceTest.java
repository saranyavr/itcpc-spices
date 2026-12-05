
package com.itcpc.spices.billing;

import com.itcpc.spices.billing.dto.CreateBillRequest;
import com.itcpc.spices.billing.entity.Bill;
import com.itcpc.spices.billing.entity.BillStatus;
import com.itcpc.spices.billing.repository.BillRepository;
import com.itcpc.spices.billing.service.BillingService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class BillingServiceTest {

    @Mock
    private BillRepository billRepository;

    @InjectMocks
    private BillingService billingService;

    // Test 1: Successfully create a bill
    @Test
    void createsUnpaidBill() {

        // Arrange
        when(billRepository.existsByLotId(10L))
                .thenReturn(false);

        when(billRepository.save(any(Bill.class)))
                .thenAnswer(invocation -> {
                    Bill bill = invocation.getArgument(0);
                    bill.setId(1L);
                    bill.setCreatedAt(LocalDateTime.now());
                    return bill;
                });

        CreateBillRequest request = new CreateBillRequest(
                10L, 20L, new BigDecimal("125.50"));

        // Act
        var response = billingService.create(request);

        // Assert
        assertEquals(1L, response.id());
        assertEquals(10L, response.lotId());
        assertEquals(20L, response.traderId());
        assertEquals(BillStatus.UNPAID, response.status());

        assertEquals(0,
                new BigDecimal("125.50")
                        .compareTo(response.totalAmount()));

        verify(billRepository).existsByLotId(10L);
        verify(billRepository).save(any(Bill.class));
    }

    // Test 2: Reject duplicate lot bill
    @Test
    void rejectsDuplicateLotBill() {

        // Arrange
        when(billRepository.existsByLotId(10L))
                .thenReturn(true);

        CreateBillRequest request = new CreateBillRequest(
                10L, 20L, new BigDecimal("125.50"));

        // Act and Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> billingService.create(request)
        );

        verify(billRepository).existsByLotId(10L);
        verify(billRepository, never()).save(any(Bill.class));
    }
}
