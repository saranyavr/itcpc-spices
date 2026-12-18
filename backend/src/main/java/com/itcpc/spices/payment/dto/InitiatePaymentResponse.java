package com.itcpc.spices.payment.dto;

public record InitiatePaymentResponse(
        Long paymentId,
        String gatewayOrderId,
        Long amountPaise,
        String currency,
        String keyId
) {}
