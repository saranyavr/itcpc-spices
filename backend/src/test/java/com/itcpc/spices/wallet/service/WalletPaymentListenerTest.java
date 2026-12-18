package com.itcpc.spices.wallet.service;

import com.itcpc.spices.payment.PaymentCompletedEvent;
import com.itcpc.spices.payment.PaymentRefundedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class WalletPaymentListenerTest {

    @Mock private WalletService walletService;
    @InjectMocks private WalletPaymentListener listener;

    @Test
    void completedPaymentCreditsTheSeller() {
        listener.onPaymentCompleted(new PaymentCompletedEvent(10L, 3L, 5L, 50000L));

        verify(walletService).creditFromPayment(5L, 10L, 3L, 50000L);
    }

    @Test
    void paymentWithoutSellerCreditsNobody() {
        listener.onPaymentCompleted(new PaymentCompletedEvent(10L, 3L, null, 50000L));

        verifyNoInteractions(walletService);
    }

    @Test
    void refundOfThePaymentThatSettledTheBillReversesTheCredit() {
        listener.onPaymentRefunded(new PaymentRefundedEvent(10L, 3L, 5L, 50000L, true));

        verify(walletService).reverseForRefund(5L, 10L, 3L, 50000L);
    }

    @Test
    void refundOfADuplicatePaymentTouchesNoWallet() {
        listener.onPaymentRefunded(new PaymentRefundedEvent(11L, 3L, 5L, 50000L, false));

        verifyNoInteractions(walletService);
    }
}
