package com.itcpc.spices.payment;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "payment.gateway")
public record PaymentGatewayProperties(
        String keyId,
        String keySecret,
        String webhookSecret,
        String baseUrl
) {}