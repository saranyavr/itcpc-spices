package com.itcpc.spices.payment.events;

public record WithdrawalFailedEvent(Long sellerId, String referenceId) {
}
