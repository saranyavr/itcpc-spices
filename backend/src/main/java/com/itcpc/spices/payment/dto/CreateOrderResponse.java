package com.itcpc.spices.payment.dto;
import java.math.BigDecimal;
public record CreateOrderResponse(Long paymentRecordId,String keyId,String orderId,BigDecimal amount,String currency,String name,String description){}
