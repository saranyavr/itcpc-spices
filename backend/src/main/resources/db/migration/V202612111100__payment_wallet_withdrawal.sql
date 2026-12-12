-- Payment module: seller wallet, withdrawal requests and webhook idempotency.
CREATE TABLE seller_wallet (
    id BIGSERIAL PRIMARY KEY,
    seller_id BIGINT NOT NULL UNIQUE REFERENCES users(user_id),
    available_balance NUMERIC(14,2) NOT NULL DEFAULT 0 CHECK (available_balance >= 0),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE seller_withdrawal (
    id BIGSERIAL PRIMARY KEY,
    seller_id BIGINT NOT NULL REFERENCES users(user_id),
    amount NUMERIC(14,2) NOT NULL CHECK (amount > 0),
    status VARCHAR(20) NOT NULL,
    reference_id VARCHAR(80) NOT NULL UNIQUE,
    failure_reason VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);
CREATE INDEX idx_seller_withdrawal_seller_created ON seller_withdrawal(seller_id, created_at DESC);

CREATE TABLE payment_processed_webhook (
    event_id VARCHAR(120) PRIMARY KEY,
    processed_at TIMESTAMP NOT NULL DEFAULT now()
);

-- NULL recipient_user_id means a global notification (e.g. daily price update).
-- Payment notifications are addressed to one seller only.
ALTER TABLE notification ADD COLUMN recipient_user_id BIGINT REFERENCES users(user_id);
CREATE INDEX idx_notification_recipient_created ON notification(recipient_user_id, created_at DESC);

CREATE TABLE wallet_transaction (
    id BIGSERIAL PRIMARY KEY,
    seller_id BIGINT NOT NULL REFERENCES users(user_id),
    amount NUMERIC(14,2) NOT NULL CHECK (amount > 0),
    type VARCHAR(20) NOT NULL,
    source_reference VARCHAR(120) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);
CREATE INDEX idx_wallet_transaction_seller_created ON wallet_transaction(seller_id, created_at DESC);
