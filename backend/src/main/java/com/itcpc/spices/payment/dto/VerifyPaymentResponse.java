package com.itcpc.spices.payment.dto;

public record VerifyPaymentResponse(
        Long paymentId,
        String status
) {}