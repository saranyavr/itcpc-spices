package com.itcpc.spices.payment.dto;
import java.math.BigDecimal;
public record WalletResponse(Long sellerId,BigDecimal availableBalance){}
