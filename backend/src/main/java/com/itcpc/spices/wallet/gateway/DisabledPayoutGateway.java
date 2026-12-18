package com.itcpc.spices.wallet.gateway;

import com.itcpc.spices.wallet.entity.PayoutMethod;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Default: automatic payouts are off until payout.gateway.provider is set. */
@Component
@ConditionalOnProperty(prefix = "payout.gateway", name = "provider", havingValue = "disabled", matchIfMissing = true)
public class DisabledPayoutGateway implements PayoutGateway {

    @Override
    public boolean enabled() {
        return false;
    }

    @Override
    public FundAccountRef createFundAccount(PayoutDestination destination) {
        throw new IllegalStateException("Automatic payouts are disabled");
    }

    @Override
    public GatewayPayout createPayout(String fundAccountId, long amountPaise, PayoutMethod method,
                                      String referenceId, String narration) {
        throw new IllegalStateException("Automatic payouts are disabled");
    }
}
