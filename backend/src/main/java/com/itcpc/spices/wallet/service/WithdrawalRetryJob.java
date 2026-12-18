package com.itcpc.spices.wallet.service;

import com.itcpc.spices.wallet.gateway.PayoutGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Picks up withdrawals that were saved but never confirmed by the gateway (server stopped, gateway timeout).
 * Re-sending is safe: the gateway treats the same reference as the same payout.
 */
@Component
public class WithdrawalRetryJob {

    private static final Logger log = LoggerFactory.getLogger(WithdrawalRetryJob.class);

    private final WithdrawalStore store;
    private final WithdrawalService service;
    private final PayoutGateway gateway;

    public WithdrawalRetryJob(WithdrawalStore store, WithdrawalService service, PayoutGateway gateway) {
        this.store = store;
        this.service = service;
        this.gateway = gateway;
    }

    @Scheduled(fixedDelay = 60_000, initialDelay = 60_000)
    public void retryPending() {
        if (!gateway.enabled()) {
            return;
        }
        for (Long id : store.pendingIdsOlderThan(Duration.ofSeconds(30))) {
            try {
                service.submit(id);
            } catch (RuntimeException e) {
                log.error("Retry of withdrawal {} failed", id, e);
            }
        }
    }
}
