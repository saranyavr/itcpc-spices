package com.itcpc.spices.billing.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateBillRequest(
        @NotNull @Positive Long lotId,
        @NotNull @Positive Long traderId,
        @NotNull @Positive @Digits(integer = 12, fraction = 2) BigDecimal totalAmount) {
}
