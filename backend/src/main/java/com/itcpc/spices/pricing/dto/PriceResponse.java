package com.itcpc.spices.pricing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PriceResponse(Long id, LocalDate priceDate, BigDecimal openPrice, BigDecimal closePrice) {
}
