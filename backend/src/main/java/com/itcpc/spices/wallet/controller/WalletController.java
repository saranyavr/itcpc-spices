package com.itcpc.spices.wallet.controller;

import com.itcpc.spices.common.dto.ApiResponse;
import com.itcpc.spices.wallet.dto.PayoutRequest;
import com.itcpc.spices.wallet.dto.WalletResponse;
import com.itcpc.spices.wallet.dto.WalletTransactionResponse;
import com.itcpc.spices.wallet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    // ---- seller (OWNER, or TRADER of type SELLER/BOTH) sees only their own wallet

    @GetMapping("/me")
    @PreAuthorize("@sellerAccess.isSeller(authentication)")
    public ApiResponse<WalletResponse> myWallet(Authentication authentication) {
        return ApiResponse.ok(walletService.getWallet(walletService.sellerIdFor(authentication.getName())));
    }

    @GetMapping("/me/transactions")
    @PreAuthorize("@sellerAccess.isSeller(authentication)")
    public ApiResponse<List<WalletTransactionResponse>> myTransactions(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long sellerId = walletService.sellerIdFor(authentication.getName());
        return ApiResponse.ok(walletService.getTransactions(sellerId, page, size));
    }

    // ---- admin

    @GetMapping("/seller/{sellerId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<WalletResponse> sellerWallet(@PathVariable Long sellerId) {
        return ApiResponse.ok(walletService.getWallet(sellerId));
    }

    @GetMapping("/seller/{sellerId}/transactions")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<WalletTransactionResponse>> sellerTransactions(
            @PathVariable Long sellerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(walletService.getTransactions(sellerId, page, size));
    }

    @PostMapping("/seller/{sellerId}/payouts")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<WalletResponse> payout(@PathVariable Long sellerId,
                                              @Valid @RequestBody PayoutRequest request) {
        return ApiResponse.ok("Payout recorded",
                walletService.recordPayout(sellerId, request.amountPaise(), request.reference(), request.note()));
    }
}
