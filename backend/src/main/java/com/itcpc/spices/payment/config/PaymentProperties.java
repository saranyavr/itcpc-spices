package com.itcpc.spices.payment.config;
import org.springframework.boot.context.properties.ConfigurationProperties;
@ConfigurationProperties(prefix="razorpay")
public record PaymentProperties(String keyId,String keySecret,String webhookSecret,String payoutWebhookSecret,String accountNumber,String currency){}
