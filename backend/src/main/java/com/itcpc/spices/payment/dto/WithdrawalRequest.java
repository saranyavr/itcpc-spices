package com.itcpc.spices.payment.dto;
import jakarta.validation.constraints.DecimalMin; import jakarta.validation.constraints.NotNull; import java.math.BigDecimal;
public record WithdrawalRequest(@NotNull @DecimalMin("1.00") BigDecimal amount){}
