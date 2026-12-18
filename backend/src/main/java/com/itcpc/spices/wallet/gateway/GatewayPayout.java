package com.itcpc.spices.wallet.gateway;

/** status is the gateway's own word: queued, pending, processing, processed, failed, rejected, reversed... */
public record GatewayPayout(String payoutId, String status, String utr) {}
