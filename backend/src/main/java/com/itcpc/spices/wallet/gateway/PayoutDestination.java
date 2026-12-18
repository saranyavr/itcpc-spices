package com.itcpc.spices.wallet.gateway;

import com.itcpc.spices.wallet.entity.PayoutMethod;

public record PayoutDestination(
        Long sellerId,
        String accountHolder,
        PayoutMethod method,
        String accountNumber,
        String ifsc,
        String upiId
) {}
