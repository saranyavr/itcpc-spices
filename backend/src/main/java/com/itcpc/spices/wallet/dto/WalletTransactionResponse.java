package com.itcpc.spices.wallet.dto;

import com.itcpc.spices.wallet.entity.WalletTransaction;

import java.time.LocalDateTime;

public record WalletTransactionResponse(
        Long id,
        String type,
        long amountPaise,
        long balanceAfterPaise,
        Long paymentId,
        String reference,
        String description,
        LocalDateTime createdAt
) {
    public static WalletTransactionResponse from(WalletTransaction t) {
        return new WalletTransactionResponse(t.getId(), t.getType().name(), t.getAmountPaise(),
                t.getBalanceAfterPaise(), t.getPaymentId(), t.getReferenceKey(),
                t.getDescription(), t.getCreatedAt());
    }
}
