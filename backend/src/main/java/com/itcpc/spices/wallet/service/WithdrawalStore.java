package com.itcpc.spices.wallet.service;

import com.itcpc.spices.wallet.dto.PayoutAccountRequest;
import com.itcpc.spices.wallet.dto.PayoutAccountResponse;
import com.itcpc.spices.wallet.dto.WithdrawalResponse;
import com.itcpc.spices.wallet.entity.PayoutMethod;
import com.itcpc.spices.wallet.entity.SellerPayoutAccount;
import com.itcpc.spices.wallet.entity.Withdrawal;
import com.itcpc.spices.wallet.entity.WithdrawalStatus;
import com.itcpc.spices.wallet.gateway.PayoutGateway;
import com.itcpc.spices.wallet.gateway.PayoutGatewayProperties;
import com.itcpc.spices.wallet.repository.SellerPayoutAccountRepository;
import com.itcpc.spices.wallet.repository.WithdrawalRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * All database work of withdrawals. Every method is its own short transaction, so no database lock is
 * held while we talk to the payout gateway (that happens in WithdrawalService).
 */
@Service
public class WithdrawalStore {

    private static final Logger log = LoggerFactory.getLogger(WithdrawalStore.class);
    private static final int MAX_PAGE_SIZE = 100;
    private static final Pattern IFSC = Pattern.compile("^[A-Z]{4}0[A-Z0-9]{6}$");
    private static final Pattern ACCOUNT_NUMBER = Pattern.compile("^[0-9]{9,18}$");
    private static final Pattern UPI = Pattern.compile("^[A-Za-z0-9._-]{2,64}@[A-Za-z][A-Za-z0-9]{1,63}$");

    private final WithdrawalRepository withdrawals;
    private final SellerPayoutAccountRepository accounts;
    private final WalletService walletService;
    private final PayoutGateway gateway;
    private final PayoutGatewayProperties props;

    public WithdrawalStore(WithdrawalRepository withdrawals,
                           SellerPayoutAccountRepository accounts,
                           WalletService walletService,
                           PayoutGateway gateway,
                           PayoutGatewayProperties props) {
        this.withdrawals = withdrawals;
        this.accounts = accounts;
        this.walletService = walletService;
        this.gateway = gateway;
        this.props = props;
    }

    // -------------------------------------------------------------------- payout account

    @Transactional(readOnly = true)
    public PayoutAccountResponse accountView(Long sellerId) {
        return accounts.findBySellerId(sellerId)
                .map(a -> PayoutAccountResponse.from(a, gateway.enabled(), props.minWithdrawalPaise()))
                .orElseGet(() -> PayoutAccountResponse.none(gateway.enabled(), props.minWithdrawalPaise()));
    }

    @Transactional(readOnly = true)
    public SellerPayoutAccount accountOf(Long sellerId) {
        return accounts.findBySellerId(sellerId)
                .orElseThrow(() -> new WalletException(HttpStatus.BAD_REQUEST, "Add your bank account or UPI id first"));
    }

    @Transactional
    public PayoutAccountResponse saveAccount(Long sellerId, PayoutAccountRequest request) {
        PayoutMethod method;
        try {
            method = PayoutMethod.valueOf(request.method().trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new WalletException(HttpStatus.BAD_REQUEST, "Method must be BANK or UPI");
        }

        String number = null;
        String ifsc = null;
        String upi = null;
        if (method == PayoutMethod.BANK) {
            number = digitsOnly(request.accountNumber());
            ifsc = request.ifsc() == null ? "" : request.ifsc().trim().toUpperCase(Locale.ROOT);
            if (!ACCOUNT_NUMBER.matcher(number).matches()) {
                throw new WalletException(HttpStatus.BAD_REQUEST, "Account number must be 9 to 18 digits");
            }
            if (!IFSC.matcher(ifsc).matches()) {
                throw new WalletException(HttpStatus.BAD_REQUEST, "IFSC code is not valid (example: HDFC0001234)");
            }
        } else {
            upi = request.upiId() == null ? "" : request.upiId().trim().toLowerCase(Locale.ROOT);
            if (!UPI.matcher(upi).matches()) {
                throw new WalletException(HttpStatus.BAD_REQUEST, "UPI id is not valid (example: name@bank)");
            }
        }

        if (withdrawals.existsBySellerIdAndStatus(sellerId, WithdrawalStatus.PENDING)) {
            throw new WalletException(HttpStatus.CONFLICT,
                    "A withdrawal is being sent to your bank. Change the account after it is submitted");
        }

        SellerPayoutAccount account = accounts.findBySellerId(sellerId)
                .orElseGet(() -> new SellerPayoutAccount(sellerId));
        boolean changed = account.getId() == null
                || account.getMethod() != method
                || !Objects.equals(account.getAccountNumber(), number)
                || !Objects.equals(account.getIfsc(), ifsc)
                || !Objects.equals(account.getUpiId(), upi);

        account.setMethod(method);
        account.setAccountHolder(request.accountHolder().trim());
        account.setAccountNumber(number);
        account.setIfsc(ifsc);
        account.setUpiId(upi);
        if (changed) {
            // The gateway copy belongs to the old details: register the new ones on the next withdrawal.
            account.setGatewayContactId(null);
            account.setGatewayFundAccountId(null);
        }
        accounts.save(account);
        return PayoutAccountResponse.from(account, gateway.enabled(), props.minWithdrawalPaise());
    }

    @Transactional
    public void saveFundAccount(Long sellerId, String contactId, String fundAccountId) {
        SellerPayoutAccount account = accountOf(sellerId);
        account.setGatewayContactId(contactId);
        account.setGatewayFundAccountId(fundAccountId);
    }

    // -------------------------------------------------------------------- withdrawals

    /**
     * Creates the withdrawal AND takes the money out of the wallet in one transaction: either both happen
     * or neither. Two clicks at the same time cannot overdraw, the wallet row is locked.
     */
    @Transactional
    public Withdrawal create(Long sellerId, long amountPaise) {
        if (amountPaise < props.minWithdrawalPaise()) {
            throw new WalletException(HttpStatus.BAD_REQUEST,
                    "Minimum withdrawal is Rs " + props.minWithdrawalPaise() / 100);
        }
        SellerPayoutAccount account = accountOf(sellerId);
        Withdrawal w = withdrawals.saveAndFlush(
                new Withdrawal(sellerId, amountPaise, account.getMethod(), account.maskedDestination()));
        walletService.debitForWithdrawal(sellerId, amountPaise, w.getId());
        return w;
    }

    @Transactional(readOnly = true)
    public Withdrawal get(Long id) {
        return withdrawals.findById(id)
                .orElseThrow(() -> new WalletException(HttpStatus.NOT_FOUND, "Withdrawal not found"));
    }

    @Transactional(readOnly = true)
    public List<Long> pendingIdsOlderThan(java.time.Duration age) {
        return withdrawals.findByStatusAndUpdatedAtBefore(WithdrawalStatus.PENDING, LocalDateTime.now().minus(age))
                .stream().map(Withdrawal::getId).toList();
    }

    @Transactional(readOnly = true)
    public List<WithdrawalResponse> listForSeller(Long sellerId, int page, int size) {
        return withdrawals.findBySellerIdOrderByIdDesc(sellerId, pageOf(page, size))
                .stream().map(WithdrawalResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<WithdrawalResponse> listAll(int page, int size) {
        return withdrawals.findAllByOrderByIdDesc(pageOf(page, size))
                .stream().map(WithdrawalResponse::from).toList();
    }

    // ------------------------------------------------------------ results from the gateway

    /** The gateway accepted the payout request. */
    @Transactional
    public void markSubmitted(Long id, String gatewayPayoutId, String gatewayStatus, String utr) {
        Withdrawal w = lock(id);
        if (w.getStatus() != WithdrawalStatus.PENDING) {
            return; // a webhook was faster
        }
        if (gatewayPayoutId != null && !gatewayPayoutId.isBlank()) {
            w.setGatewayPayoutId(gatewayPayoutId);
        }
        // A fresh payout is always at least "on its way", even if the gateway word is one we do not know.
        w.setStatus(WithdrawalStatus.PROCESSING);
        applyGatewayStatus(w, gatewayStatus, utr, null);
    }

    /** The gateway clearly refused the payout: give the money back to the wallet. */
    @Transactional
    public void failAndRefund(Long id, String reason) {
        refund(lock(id), WithdrawalStatus.FAILED, reason);
    }

    /** Called by the gateway webhook. Unknown payouts are ignored so the gateway stops retrying. */
    @Transactional
    public void applyWebhook(String gatewayPayoutId, String referenceId, String gatewayStatus,
                             String utr, String reason) {
        Long id = null;
        if (gatewayPayoutId != null && !gatewayPayoutId.isBlank()) {
            id = withdrawals.findByGatewayPayoutId(gatewayPayoutId).map(Withdrawal::getId).orElse(null);
        }
        if (id == null && referenceId != null && referenceId.startsWith("WD-")) {
            try {
                id = Long.parseLong(referenceId.substring(3));
            } catch (NumberFormatException ignored) {
                // falls through to "unknown payout"
            }
        }
        if (id == null) {
            log.warn("Payout webhook for unknown payout {} / {}", gatewayPayoutId, referenceId);
            return;
        }
        Withdrawal w = withdrawals.findByIdForUpdate(id).orElse(null);
        if (w == null) {
            log.warn("Payout webhook for missing withdrawal {}", id);
            return;
        }
        if (w.getGatewayPayoutId() == null && gatewayPayoutId != null && !gatewayPayoutId.isBlank()) {
            w.setGatewayPayoutId(gatewayPayoutId);
        }
        applyGatewayStatus(w, gatewayStatus, utr, reason);
    }

    // ------------------------------------------------------------------------ internals

    private void applyGatewayStatus(Withdrawal w, String gatewayStatus, String utr, String reason) {
        String status = gatewayStatus == null ? "" : gatewayStatus.toLowerCase(Locale.ROOT);
        WithdrawalStatus current = w.getStatus();
        switch (status) {
            case "processed" -> {
                if (current == WithdrawalStatus.PENDING || current == WithdrawalStatus.PROCESSING) {
                    w.setStatus(WithdrawalStatus.PROCESSED);
                    if (utr != null && !utr.isBlank()) {
                        w.setUtr(utr);
                    }
                }
            }
            case "queued", "pending", "processing" -> {
                if (current == WithdrawalStatus.PENDING) {
                    w.setStatus(WithdrawalStatus.PROCESSING);
                }
            }
            case "failed", "rejected", "cancelled" -> {
                if (current == WithdrawalStatus.PENDING || current == WithdrawalStatus.PROCESSING) {
                    refund(w, WithdrawalStatus.FAILED, reason);
                }
            }
            case "reversed" -> {
                if (current != WithdrawalStatus.FAILED && current != WithdrawalStatus.REVERSED) {
                    refund(w, WithdrawalStatus.REVERSED, reason);
                }
            }
            default -> log.debug("Payout status '{}' ignored for withdrawal {}", status, w.getId());
        }
    }

    private void refund(Withdrawal w, WithdrawalStatus finalStatus, String reason) {
        if (w.getStatus() == WithdrawalStatus.FAILED || w.getStatus() == WithdrawalStatus.REVERSED) {
            return; // money already returned
        }
        walletService.creditBackWithdrawal(w.getSellerId(), w.getAmountPaise(), w.getId());
        w.setStatus(finalStatus);
        w.setFailureReason(truncate(reason));
        log.warn("Withdrawal {} {}: {} paise returned to seller {}", w.getId(), finalStatus, w.getAmountPaise(), w.getSellerId());
    }

    private Withdrawal lock(Long id) {
        return withdrawals.findByIdForUpdate(id)
                .orElseThrow(() -> new WalletException(HttpStatus.NOT_FOUND, "Withdrawal not found"));
    }

    private static PageRequest pageOf(int page, int size) {
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE));
    }

    private static String digitsOnly(String value) {
        return value == null ? "" : value.replaceAll("[\\s-]", "");
    }

    private static String truncate(String value) {
        if (value == null) {
            return null;
        }
        return value.length() <= 255 ? value : value.substring(0, 255);
    }
}
