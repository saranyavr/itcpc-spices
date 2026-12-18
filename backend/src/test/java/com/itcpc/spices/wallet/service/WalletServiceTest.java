package com.itcpc.spices.wallet.service;

import com.itcpc.spices.user.UserApi;
import com.itcpc.spices.wallet.dto.WalletResponse;
import com.itcpc.spices.wallet.entity.Wallet;
import com.itcpc.spices.wallet.entity.WalletTransaction;
import com.itcpc.spices.wallet.entity.WalletTransactionType;
import com.itcpc.spices.wallet.repository.WalletRepository;
import com.itcpc.spices.wallet.repository.WalletTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    private static final Long SELLER = 5L;

    @Mock private WalletRepository walletRepository;
    @Mock private WalletTransactionRepository transactionRepository;
    @Mock private UserApi userApi;

    private WalletService service;

    @BeforeEach
    void setUp() {
        service = new WalletService(walletRepository, transactionRepository, userApi);
    }

    private Wallet walletWithBalance(long balancePaise) {
        Wallet wallet = new Wallet(SELLER);
        wallet.setBalancePaise(balancePaise);
        when(walletRepository.findBySellerIdForUpdate(SELLER)).thenReturn(Optional.of(wallet));
        return wallet;
    }

    @Test
    void paymentCreditsSellerAndWritesLedgerLine() {
        Wallet wallet = walletWithBalance(1000);

        service.creditFromPayment(SELLER, 10L, 3L, 50000L);

        assertEquals(51000L, wallet.getBalancePaise());
        verify(walletRepository).createIfMissing(SELLER);
        ArgumentCaptor<WalletTransaction> tx = ArgumentCaptor.forClass(WalletTransaction.class);
        verify(transactionRepository).save(tx.capture());
        assertEquals(WalletTransactionType.PAYMENT_CREDIT, tx.getValue().getType());
        assertEquals(50000L, tx.getValue().getAmountPaise());
        assertEquals(51000L, tx.getValue().getBalanceAfterPaise());
        assertEquals("PAYMENT:10", tx.getValue().getReferenceKey());
    }

    @Test
    void creditingTheSamePaymentTwiceOnlyCountsOnce() {
        Wallet wallet = walletWithBalance(1000);
        when(transactionRepository.existsByReferenceKey("PAYMENT:10")).thenReturn(true);

        service.creditFromPayment(SELLER, 10L, 3L, 50000L);

        assertEquals(1000L, wallet.getBalancePaise());
        verify(transactionRepository, never()).save(any(WalletTransaction.class));
    }

    @Test
    void refundOfAPaymentThatNeverCreditedTheWalletDoesNothing() {
        service.reverseForRefund(SELLER, 10L, 3L, 50000L);

        verify(walletRepository, never()).findBySellerIdForUpdate(any());
        verify(transactionRepository, never()).save(any(WalletTransaction.class));
    }

    @Test
    void refundTakesTheCreditBack() {
        Wallet wallet = walletWithBalance(50000);
        when(transactionRepository.existsByReferenceKey("PAYMENT:10")).thenReturn(true);
        when(transactionRepository.existsByReferenceKey("REFUND:10")).thenReturn(false);

        service.reverseForRefund(SELLER, 10L, 3L, 50000L);

        assertEquals(0L, wallet.getBalancePaise());
        ArgumentCaptor<WalletTransaction> tx = ArgumentCaptor.forClass(WalletTransaction.class);
        verify(transactionRepository).save(tx.capture());
        assertEquals(WalletTransactionType.REFUND_REVERSAL, tx.getValue().getType());
        assertEquals(-50000L, tx.getValue().getAmountPaise());
    }

    @Test
    void refundAfterPayoutMayLeaveANegativeBalance() {
        Wallet wallet = walletWithBalance(0);
        when(transactionRepository.existsByReferenceKey("PAYMENT:10")).thenReturn(true);
        when(transactionRepository.existsByReferenceKey("REFUND:10")).thenReturn(false);

        service.reverseForRefund(SELLER, 10L, 3L, 50000L);

        assertEquals(-50000L, wallet.getBalancePaise());
    }

    @Test
    void payoutReducesBalance() {
        Wallet wallet = walletWithBalance(80000);
        when(walletRepository.findBySellerId(SELLER)).thenReturn(Optional.of(wallet));

        WalletResponse response = service.recordPayout(SELLER, 30000L, "UTR1", "June settlement");

        assertEquals(50000L, wallet.getBalancePaise());
        assertEquals(50000L, response.balancePaise());
        ArgumentCaptor<WalletTransaction> tx = ArgumentCaptor.forClass(WalletTransaction.class);
        verify(transactionRepository).save(tx.capture());
        assertEquals(WalletTransactionType.PAYOUT, tx.getValue().getType());
        assertEquals(-30000L, tx.getValue().getAmountPaise());
        assertEquals("PAYOUT:UTR1", tx.getValue().getReferenceKey());
    }

    @Test
    void payoutLargerThanBalanceIsRejected() {
        Wallet wallet = walletWithBalance(1000);

        WalletException ex = assertThrows(WalletException.class,
                () -> service.recordPayout(SELLER, 5000L, "UTR1", null));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals(1000L, wallet.getBalancePaise());
        verify(transactionRepository, never()).save(any(WalletTransaction.class));
    }

    @Test
    void recordingTheSamePayoutReferenceTwiceIsIgnored() {
        Wallet wallet = walletWithBalance(80000);
        when(walletRepository.findBySellerId(SELLER)).thenReturn(Optional.of(wallet));
        when(transactionRepository.existsByReferenceKey("PAYOUT:UTR1")).thenReturn(true);

        service.recordPayout(SELLER, 30000L, "UTR1", null);

        assertEquals(80000L, wallet.getBalancePaise());
        verify(transactionRepository, never()).save(any(WalletTransaction.class));
    }

    @Test
    void sellerWithoutWalletSeesZeroBalance() {
        when(walletRepository.findBySellerId(SELLER)).thenReturn(Optional.empty());

        WalletResponse response = service.getWallet(SELLER);

        assertEquals(0L, response.balancePaise());
        assertEquals(SELLER, response.sellerId());
    }

    @Test
    void usernameIsMappedToSellerId() {
        when(userApi.findUserIdByUsername("owner1")).thenReturn(Optional.of(SELLER));

        assertEquals(SELLER, service.sellerIdFor("owner1"));
    }
}
