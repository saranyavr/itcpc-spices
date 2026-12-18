package com.itcpc.spices.wallet.dto;

import com.itcpc.spices.wallet.entity.SellerPayoutAccount;

public record PayoutAccountResponse(
        boolean configured,
        String method,
        String accountHolder,
        String destination,
        boolean payoutsEnabled,
        long minWithdrawalPaise
) {
    public static PayoutAccountResponse from(SellerPayoutAccount a, boolean payoutsEnabled, long minWithdrawalPaise) {
        return new PayoutAccountResponse(true, a.getMethod().name(), a.getAccountHolder(),
                a.maskedDestination(), payoutsEnabled, minWithdrawalPaise);
    }

    public static PayoutAccountResponse none(boolean payoutsEnabled, long minWithdrawalPaise) {
        return new PayoutAccountResponse(false, null, null, null, payoutsEnabled, minWithdrawalPaise);
    }
}
