package com.itcpc.spices.pricing.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreatePriceRequest(
        @NotNull LocalDate priceDate,
        @NotNull @DecimalMin(value = "0.01", message = "must be greater than 0") BigDecimal openPrice) {
}
