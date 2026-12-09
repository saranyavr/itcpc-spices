package com.itcpc.spices.pricing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PriceUpdateMessage(
        Long id,
        LocalDate priceDate,
        BigDecimal openPrice,
        BigDecimal closePrice,
        String type          // "PRICE_OPEN" or "PRICE_CLOSE"
) {}
