package com.itcpc.spices.wallet.gateway;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings for automatic seller payouts (RazorpayX).
 * provider: "disabled" (default, withdraw button is off), "mock" (local testing, no real money) or "razorpayx".
 */
@ConfigurationProperties(prefix = "payout.gateway")
public record PayoutGatewayProperties(
        String provider,
        String keyId,
        String keySecret,
        /** The RazorpayX account number money is paid out from (not the seller's account). */
        String accountNumber,
        String webhookSecret,
        String baseUrl,
        Long minWithdrawalPaise
) {
    public PayoutGatewayProperties {
        provider = (provider == null || provider.isBlank()) ? "disabled" : provider.trim().toLowerCase();
        baseUrl = (baseUrl == null || baseUrl.isBlank()) ? "https://api.razorpay.com" : baseUrl;
        minWithdrawalPaise = (minWithdrawalPaise == null || minWithdrawalPaise <= 0) ? 10_000L : minWithdrawalPaise;
    }
}
