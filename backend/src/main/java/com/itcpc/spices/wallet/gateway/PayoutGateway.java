package com.itcpc.spices.wallet.gateway;

import com.itcpc.spices.wallet.entity.PayoutMethod;

public interface PayoutGateway {

    /** False when payouts are switched off in config: the withdraw button must not work. */
    boolean enabled();

    /** Registers the seller's bank / UPI with the gateway. Done once per seller account. */
    FundAccountRef createFundAccount(PayoutDestination destination);

    /** referenceId doubles as the idempotency key, so sending the same one twice pays only once. */
    GatewayPayout createPayout(String fundAccountId, long amountPaise, PayoutMethod method,
                               String referenceId, String narration);
}
