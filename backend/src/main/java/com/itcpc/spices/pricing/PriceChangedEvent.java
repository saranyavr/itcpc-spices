package com.itcpc.spices.pricing;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PriceChangedEvent(LocalDate priceDate, BigDecimal openPrice, BigDecimal closePrice)
{
}