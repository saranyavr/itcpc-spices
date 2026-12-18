package com.itcpc.spices.payment;

public record PayableBill(
        Long billId,
        Long traderId,
        Long sellerId,
        long amountPaise,
        boolean paid
) {}
