package com.itcpc.spices.wallet.service;

import com.itcpc.spices.wallet.dto.PayoutAccountRequest;
import com.itcpc.spices.wallet.dto.PayoutAccountResponse;
import com.itcpc.spices.wallet.dto.WithdrawalResponse;
import com.itcpc.spices.wallet.entity.SellerPayoutAccount;
import com.itcpc.spices.wallet.entity.Withdrawal;
import com.itcpc.spices.wallet.entity.WithdrawalStatus;
import com.itcpc.spices.wallet.gateway.FundAccountRef;
import com.itcpc.spices.wallet.gateway.GatewayPayout;
import com.itcpc.spices.wallet.gateway.PayoutDestination;
import com.itcpc.spices.wallet.gateway.PayoutGateway;
import com.itcpc.spices.wallet.gateway.PayoutGatewayException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Seller cash-out, fully automatic (no admin step).
 * 1. one transaction: create the withdrawal and debit the wallet
 * 2. no transaction: call the payout gateway
 * 3. one transaction: store the result (or give the money back if the gateway said no)
 * Deliberately NOT @Transactional: a slow gateway must never hold a database lock.
 */
@Service
public class WithdrawalService {

    private static final Logger log = LoggerFactory.getLogger(WithdrawalService.class);
    private static final String NARRATION = "ITCPC Spices payout";

    private final WalletService walletService;
    private final WithdrawalStore store;
    private final PayoutGateway gateway;

    public WithdrawalService(WalletService walletService, WithdrawalStore store, PayoutGateway gateway) {
        this.walletService = walletService;
        this.store = store;
        this.gateway = gateway;
    }

    public PayoutAccountResponse getAccount(String username) {
        return store.accountView(walletService.sellerIdFor(username));
    }

    public PayoutAccountResponse saveAccount(String username, PayoutAccountRequest request) {
        return store.saveAccount(walletService.sellerIdFor(username), request);
    }

    public List<WithdrawalResponse> myWithdrawals(String username, int page, int size) {
        return store.listForSeller(walletService.sellerIdFor(username), page, size);
    }

    public List<WithdrawalResponse> allWithdrawals(int page, int size) {
        return store.listAll(page, size);
    }

    public WithdrawalResponse withdraw(String username, long amountPaise) {
        if (!gateway.enabled()) {
            throw new WalletException(HttpStatus.SERVICE_UNAVAILABLE, "Automatic payouts are not enabled yet");
        }
        Long sellerId = walletService.sellerIdFor(username);
        Withdrawal created = store.create(sellerId, amountPaise);
        submit(created.getId());
        return WithdrawalResponse.from(store.get(created.getId()));
    }

    /** Sends a PENDING withdrawal to the gateway. Safe to call again: the gateway ignores a repeated reference. */
    public void submit(Long withdrawalId) {
        Withdrawal w = store.get(withdrawalId);
        if (w.getStatus() != WithdrawalStatus.PENDING) {
            return;
        }
        try {
            SellerPayoutAccount account = store.accountOf(w.getSellerId());
            String fundAccountId = account.getGatewayFundAccountId();
            if (fundAccountId == null || fundAccountId.isBlank()) {
                FundAccountRef ref = gateway.createFundAccount(new PayoutDestination(
                        w.getSellerId(), account.getAccountHolder(), account.getMethod(),
                        account.getAccountNumber(), account.getIfsc(), account.getUpiId()));
                store.saveFundAccount(w.getSellerId(), ref.contactId(), ref.fundAccountId());
                fundAccountId = ref.fundAccountId();
            }
            GatewayPayout payout = gateway.createPayout(fundAccountId, w.getAmountPaise(), w.getMethod(),
                    "WD-" + w.getId(), NARRATION);
            store.markSubmitted(w.getId(), payout.payoutId(), payout.status(), payout.utr());
        } catch (PayoutGatewayException e) {
            if (e.isRetryable()) {
                log.warn("Withdrawal {} not confirmed by the gateway yet, will retry: {}", w.getId(), e.getMessage());
            } else {
                store.failAndRefund(w.getId(), e.getMessage());
            }
        }
    }
}
