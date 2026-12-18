package com.itcpc.spices.payment.gateway;

public record GatewayOrder(
        String orderId,
        Long amountPaise,
        String currency
) {}