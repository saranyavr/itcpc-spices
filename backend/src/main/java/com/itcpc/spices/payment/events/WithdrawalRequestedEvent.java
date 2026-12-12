package com.itcpc.spices.payment.events;

import java.math.BigDecimal;

public record WithdrawalRequestedEvent(Long sellerId, String referenceId, BigDecimal amount) {
}
