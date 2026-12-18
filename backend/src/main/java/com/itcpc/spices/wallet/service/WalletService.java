package com.itcpc.spices.wallet.service;

import com.itcpc.spices.user.UserApi;
import com.itcpc.spices.wallet.dto.WalletResponse;
import com.itcpc.spices.wallet.dto.WalletTransactionResponse;
import com.itcpc.spices.wallet.entity.Wallet;
import com.itcpc.spices.wallet.entity.WalletTransaction;
import com.itcpc.spices.wallet.entity.WalletTransactionType;
import com.itcpc.spices.wallet.repository.WalletRepository;
import com.itcpc.spices.wallet.repository.WalletTransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WalletService {

    private static final Logger log = LoggerFactory.getLogger(WalletService.class);
    private static final int MAX_PAGE_SIZE = 100;

    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final UserApi userApi;

    public WalletService(WalletRepository walletRepository,
                         WalletTransactionRepository transactionRepository,
                         UserApi userApi) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.userApi = userApi;
    }

    // ---------------------------------------------------------- called by payment events

    /** Seller receives the money of a paid bill. Safe to call twice for the same payment. */
    @Transactional
    public void creditFromPayment(Long sellerId, Long paymentId, Long billId, long amountPaise) {
        apply(sellerId, amountPaise, WalletTransactionType.PAYMENT_CREDIT,
                paymentKey(paymentId), paymentId,
                "Payment #" + paymentId + " received for bill #" + billId, true);
    }

    /**
     * A refund takes the earlier credit back. Does nothing if that payment never credited this wallet
     * (for example payments made before wallets existed). The balance may go negative when the seller
     * was already paid out: that is money the seller owes, and it is visible to the admin.
     */
    @Transactional
    public void reverseForRefund(Long sellerId, Long paymentId, Long billId, long amountPaise) {
        if (!transactionRepository.existsByReferenceKey(paymentKey(paymentId))) {
            log.info("Refund of payment {}: no wallet credit exists, nothing to reverse", paymentId);
            return;
        }
        apply(sellerId, -amountPaise, WalletTransactionType.REFUND_REVERSAL,
                "REFUND:" + paymentId, paymentId,
                "Payment #" + paymentId + " for bill #" + billId + " was refunded", true);
    }

    // ------------------------------------------------------------------------- payouts

    /** Admin records that the seller was paid out of the wallet (bank transfer done outside this app). */
    @Transactional
    public WalletResponse recordPayout(Long sellerId, long amountPaise, String reference, String note) {
        if (amountPaise <= 0) {
            throw new WalletException(HttpStatus.BAD_REQUEST, "Payout amount must be greater than zero");
        }
        String description = "Payout, ref " + reference + ((note == null || note.isBlank()) ? "" : " - " + note);
        apply(sellerId, -amountPaise, WalletTransactionType.PAYOUT,
                "PAYOUT:" + reference, null, description, false);
        return getWallet(sellerId);
    }

    // ----------------------------------------------------------- automatic withdrawals

    /** Seller cashes out: take the money out of the wallet. Fails with 409 when the balance is too low. */
    @Transactional
    public void debitForWithdrawal(Long sellerId, long amountPaise, Long withdrawalId) {
        apply(sellerId, -amountPaise, WalletTransactionType.WITHDRAWAL,
                "WITHDRAW:" + withdrawalId, null, "Withdrawal #" + withdrawalId, false);
    }

    /** The automatic payout failed or bounced: give the money back. Safe to call twice. */
    @Transactional
    public void creditBackWithdrawal(Long sellerId, long amountPaise, Long withdrawalId) {
        apply(sellerId, amountPaise, WalletTransactionType.WITHDRAWAL_REVERSAL,
                "WITHDRAW_REVERSAL:" + withdrawalId, null,
                "Withdrawal #" + withdrawalId + " did not reach the bank, money returned", true);
    }

    // ----------------------------------------------------------------------------- reads

    @Transactional(readOnly = true)
    public Long sellerIdFor(String username) {
        return userApi.findUserIdByUsername(username)
                .orElseThrow(() -> new WalletException(HttpStatus.FORBIDDEN, "User not found"));
    }

    @Transactional(readOnly = true)
    public WalletResponse getWallet(Long sellerId) {
        return walletRepository.findBySellerId(sellerId)
                .map(WalletResponse::from)
                .orElseGet(() -> WalletResponse.empty(sellerId));
    }

    @Transactional(readOnly = true)
    public List<WalletTransactionResponse> getTransactions(Long sellerId, int page, int size) {
        Wallet wallet = walletRepository.findBySellerId(sellerId).orElse(null);
        if (wallet == null) {
            return List.of();
        }
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return transactionRepository
                .findByWalletIdOrderByIdDesc(wallet.getId(), PageRequest.of(Math.max(page, 0), safeSize))
                .stream()
                .map(WalletTransactionResponse::from)
                .toList();
    }

    // ------------------------------------------------------------------------ internals

    private void apply(Long sellerId, long signedAmountPaise, WalletTransactionType type,
                       String referenceKey, Long paymentId, String description, boolean allowNegative) {
        walletRepository.createIfMissing(sellerId);
        Wallet wallet = walletRepository.findBySellerIdForUpdate(sellerId)
                .orElseThrow(() -> new IllegalStateException("Wallet missing for seller " + sellerId));

        // Checked AFTER the row lock so two parallel requests with the same reference cannot both pass.
        if (transactionRepository.existsByReferenceKey(referenceKey)) {
            log.info("Wallet entry {} already recorded, ignoring duplicate", referenceKey);
            return;
        }

        long newBalance = Math.addExact(wallet.getBalancePaise(), signedAmountPaise);
        if (newBalance < 0 && !allowNegative) {
            throw new WalletException(HttpStatus.CONFLICT, "Insufficient wallet balance");
        }

        wallet.setBalancePaise(newBalance);
        transactionRepository.save(new WalletTransaction(
                wallet.getId(), type, signedAmountPaise, newBalance, referenceKey, paymentId, description));

        log.info("Wallet of seller {}: {} {} paise, balance now {} paise",
                sellerId, type, signedAmountPaise, newBalance);
    }

    private static String paymentKey(Long paymentId) {
        return "PAYMENT:" + paymentId;
    }
}
