package com.itcpc.spices.wallet.gateway;

import com.itcpc.spices.wallet.entity.PayoutMethod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** For local testing only: pretends every payout succeeded. NO real money moves. */
@Component
@ConditionalOnProperty(prefix = "payout.gateway", name = "provider", havingValue = "mock")
public class MockPayoutGateway implements PayoutGateway {

    private static final Logger log = LoggerFactory.getLogger(MockPayoutGateway.class);

    public MockPayoutGateway() {
        log.warn("MOCK payout gateway is active: withdrawals are marked paid but NO real money moves");
    }

    @Override
    public boolean enabled() {
        return true;
    }

    @Override
    public FundAccountRef createFundAccount(PayoutDestination destination) {
        return new FundAccountRef("cont_mock_" + destination.sellerId(), "fa_mock_" + destination.sellerId());
    }

    @Override
    public GatewayPayout createPayout(String fundAccountId, long amountPaise, PayoutMethod method,
                                      String referenceId, String narration) {
        log.warn("MOCK payout {}: {} paise to {}", referenceId, amountPaise, fundAccountId);
        return new GatewayPayout("pout_mock_" + referenceId, "processed", "MOCKUTR" + referenceId.replace("-", ""));
    }
}
