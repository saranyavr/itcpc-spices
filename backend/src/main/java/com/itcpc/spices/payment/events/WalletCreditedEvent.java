package com.itcpc.spices.payment.events;

import java.math.BigDecimal;

public record WalletCreditedEvent(Long sellerId, BigDecimal amount, String sourceReference) {
}
