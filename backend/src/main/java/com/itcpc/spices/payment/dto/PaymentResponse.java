package com.itcpc.spices.payment.dto;

import com.itcpc.spices.payment.entity.Payment;

import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        Long billId,
        Long amountPaise,
        String currency,
        String status,
        String gatewayOrderId,
        String gatewayPaymentId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(
                p.getId(),
                p.getBillId(),
                p.getAmountPaise(),
                p.getCurrency(),
                p.getStatus().name(),
                p.getGatewayOrderId(),
                p.getGatewayPaymentId(),
                p.getCreatedAt(),
                p.getUpdatedAt());
    }
}
