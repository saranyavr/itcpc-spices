package com.itcpc.spices.payment.gateway;

public interface PaymentGateway {

    GatewayOrder createOrder(Long amountPaise, String currency, String receipt);

    GatewayRefund refund(String gatewayPaymentId, Long amountPaise, String receipt);
}
