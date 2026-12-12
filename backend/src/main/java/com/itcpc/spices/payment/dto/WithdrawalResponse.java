package com.itcpc.spices.payment.dto;
import java.math.BigDecimal; import java.time.LocalDateTime;
public record WithdrawalResponse(Long id,BigDecimal amount,String status,String referenceId,String payoutId,LocalDateTime createdAt){}
