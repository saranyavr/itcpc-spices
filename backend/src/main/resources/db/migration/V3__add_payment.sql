CREATE TABLE payments (
                          id                  BIGSERIAL PRIMARY KEY,
                          bill_id             BIGINT       NOT NULL,
                          amount_paise        BIGINT       NOT NULL CHECK (amount_paise > 0),
                          currency            VARCHAR(3)   NOT NULL DEFAULT 'INR',
                          status              VARCHAR(20)  NOT NULL,
                          gateway_order_id    VARCHAR(100) UNIQUE,
                          gateway_payment_id  VARCHAR(100) UNIQUE,
                          created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_payments_bill_id ON payments (bill_id);

CREATE TABLE payment_webhook_events (
                                        id            BIGSERIAL PRIMARY KEY,
                                        event_id      VARCHAR(100) NOT NULL UNIQUE,
                                        payload       TEXT         NOT NULL,
                                        processed_at  TIMESTAMP
);