package com.itcpc.spices.wallet.dto;

import com.itcpc.spices.wallet.entity.Withdrawal;

import java.time.LocalDateTime;

public record WithdrawalResponse(
        Long id,
        Long sellerId,
        long amountPaise,
        String status,
        String method,
        String destination,
        String utr,
        String failureReason,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static WithdrawalResponse from(Withdrawal w) {
        return new WithdrawalResponse(w.getId(), w.getSellerId(), w.getAmountPaise(), w.getStatus().name(),
                w.getMethod().name(), w.getDestination(), w.getUtr(), w.getFailureReason(),
                w.getCreatedAt(), w.getUpdatedAt());
    }
}
