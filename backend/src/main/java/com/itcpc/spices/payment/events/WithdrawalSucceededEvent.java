package com.itcpc.spices.payment.events;

import java.math.BigDecimal;

public record WithdrawalSucceededEvent(Long sellerId, String referenceId, BigDecimal amount) {
}
