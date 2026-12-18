package com.itcpc.spices.wallet.gateway;

/**
 * retryable = true: we do not know if the gateway got the request (timeout, 5xx). Safe to send again
 * because every payout carries an idempotency key.
 * retryable = false: the gateway clearly said no. The wallet debit must be undone.
 */
public class PayoutGatewayException extends RuntimeException {

    private final boolean retryable;

    public PayoutGatewayException(boolean retryable, String message) {
        super(message);
        this.retryable = retryable;
    }

    public PayoutGatewayException(boolean retryable, String message, Throwable cause) {
        super(message, cause);
        this.retryable = retryable;
    }

    public boolean isRetryable() {
        return retryable;
    }
}
