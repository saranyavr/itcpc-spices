package com.itcpc.spices.billing.dto;

import com.itcpc.spices.billing.entity.Bill;
import com.itcpc.spices.billing.entity.BillStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BillResponse(
        Long id,
        Long lotId,
        Long traderId,
        Long sellerId,
        BigDecimal totalAmount,
        BillStatus status,
        LocalDateTime createdAt) {

    public static BillResponse from(Bill bill) {
        return new BillResponse(
                bill.getId(),
                bill.getLotId(),
                bill.getTraderId(),
                bill.getSellerId(),
                bill.getTotalAmount(),
                bill.getStatus(),
                bill.getCreatedAt());
    }
}
