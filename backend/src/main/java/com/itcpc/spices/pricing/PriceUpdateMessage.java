package com.itcpc.spices.pricing;

import java.math.BigDecimal;

public record PriceUpdateMessage(
        String priceDate,
        BigDecimal openPrice,
        BigDecimal closePrice
) {}