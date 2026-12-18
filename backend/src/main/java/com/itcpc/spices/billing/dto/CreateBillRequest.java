package com.itcpc.spices.billing.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateBillRequest(
        @NotNull @Positive Long lotId,
        @NotNull @Positive Long traderId,
        @NotNull @Positive @Digits(integer = 12, fraction = 2) BigDecimal totalAmount,
        /** Seller who receives the money in their wallet once the trader pays. Optional for old clients. */
        @Positive Long sellerId) {

    public CreateBillRequest(Long lotId, Long traderId, BigDecimal totalAmount) {
        this(lotId, traderId, totalAmount, null);
    }
}
