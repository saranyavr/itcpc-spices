package com.itcpc.spices.pricing.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ClosePriceRequest(
        @NotNull @DecimalMin(value = "0.01", message = "must be greater than 0") BigDecimal closePrice) {
}
