package com.itcpc.spices.payment.gateway;

public record GatewayRefund(
        String refundId,
        String status
) {}
