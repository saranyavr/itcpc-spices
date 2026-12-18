package com.itcpc.spices.wallet.dto;

import com.itcpc.spices.wallet.entity.Wallet;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WalletResponse(
        Long sellerId,
        long balancePaise,
        BigDecimal balance,
        String currency,
        LocalDateTime updatedAt
) {
    public static WalletResponse from(Wallet w) {
        return new WalletResponse(w.getSellerId(), w.getBalancePaise(),
                BigDecimal.valueOf(w.getBalancePaise(), 2), "INR", w.getUpdatedAt());
    }

    /** A seller who never received money has no wallet row yet: show zero instead of an error. */
    public static WalletResponse empty(Long sellerId) {
        return new WalletResponse(sellerId, 0L, BigDecimal.valueOf(0L, 2), "INR", null);
    }
}
