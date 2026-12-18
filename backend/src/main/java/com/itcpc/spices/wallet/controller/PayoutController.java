package com.itcpc.spices.wallet.controller;

import com.itcpc.spices.common.dto.ApiResponse;
import com.itcpc.spices.wallet.dto.PayoutAccountRequest;
import com.itcpc.spices.wallet.dto.PayoutAccountResponse;
import com.itcpc.spices.wallet.dto.WithdrawRequest;
import com.itcpc.spices.wallet.dto.WithdrawalResponse;
import com.itcpc.spices.wallet.service.PayoutWebhookService;
import com.itcpc.spices.wallet.service.WithdrawalService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Seller cash-out: bank / UPI details, withdraw, history. Money leaves automatically, no admin step. */
@RestController
@RequestMapping("/api/wallet")
public class PayoutController {

    private final WithdrawalService withdrawalService;
    private final PayoutWebhookService webhookService;

    public PayoutController(WithdrawalService withdrawalService, PayoutWebhookService webhookService) {
        this.withdrawalService = withdrawalService;
        this.webhookService = webhookService;
    }

    // ---- seller (OWNER, or TRADER of type SELLER/BOTH)

    @GetMapping("/me/payout-account")
    @PreAuthorize("@sellerAccess.isSeller(authentication)")
    public ApiResponse<PayoutAccountResponse> myAccount(Authentication authentication) {
        return ApiResponse.ok(withdrawalService.getAccount(authentication.getName()));
    }

    @PutMapping("/me/payout-account")
    @PreAuthorize("@sellerAccess.isSeller(authentication)")
    public ApiResponse<PayoutAccountResponse> saveMyAccount(Authentication authentication,
                                                            @Valid @RequestBody PayoutAccountRequest request) {
        return ApiResponse.ok("Payout account saved", withdrawalService.saveAccount(authentication.getName(), request));
    }

    @PostMapping("/me/withdrawals")
    @PreAuthorize("@sellerAccess.isSeller(authentication)")
    public ApiResponse<WithdrawalResponse> withdraw(Authentication authentication,
                                                    @Valid @RequestBody WithdrawRequest request) {
        return ApiResponse.ok("Withdrawal started",
                withdrawalService.withdraw(authentication.getName(), request.amountPaise()));
    }

    @GetMapping("/me/withdrawals")
    @PreAuthorize("@sellerAccess.isSeller(authentication)")
    public ApiResponse<List<WithdrawalResponse>> myWithdrawals(Authentication authentication,
                                                               @RequestParam(defaultValue = "0") int page,
                                                               @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(withdrawalService.myWithdrawals(authentication.getName(), page, size));
    }

    // ---- admin: watch only

    @GetMapping("/withdrawals")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<WithdrawalResponse>> allWithdrawals(@RequestParam(defaultValue = "0") int page,
                                                                @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(withdrawalService.allWithdrawals(page, size));
    }

    // ---- gateway

    /** Public endpoint (see SecurityConfig). Protected by the RazorpayX signature instead of a JWT. */
    @PostMapping("/payouts/webhook")
    public ResponseEntity<Void> webhook(@RequestBody String rawBody,
                                        @RequestHeader("X-Razorpay-Signature") String signature) {
        webhookService.handle(rawBody, signature);
        return ResponseEntity.ok().build();
    }
}
