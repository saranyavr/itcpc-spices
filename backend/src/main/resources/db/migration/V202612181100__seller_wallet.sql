-- Seller on the bill, and on the payment (so events carry it without payment reading billing).
ALTER TABLE bill ADD COLUMN seller_id BIGINT REFERENCES users (user_id);
ALTER TABLE payments ADD COLUMN seller_id BIGINT;

UPDATE payments p
SET seller_id = b.seller_id
FROM bill b
WHERE b.id = p.bill_id;

CREATE INDEX idx_bill_seller ON bill (seller_id);

-- One wallet per seller. Balance in paise.
CREATE TABLE wallet (
    id            BIGSERIAL PRIMARY KEY,
    seller_id     BIGINT      NOT NULL UNIQUE REFERENCES users (user_id),
    balance_paise BIGINT      NOT NULL DEFAULT 0,
    created_at    TIMESTAMP   NOT NULL DEFAULT now(),
    updated_at    TIMESTAMP   NOT NULL DEFAULT now()
);

-- Append-only ledger. reference_key UNIQUE makes every credit / reversal / payout idempotent.
CREATE TABLE wallet_transaction (
    id                  BIGSERIAL PRIMARY KEY,
    wallet_id           BIGINT       NOT NULL REFERENCES wallet (id),
    type                VARCHAR(30)  NOT NULL,
    amount_paise        BIGINT       NOT NULL CHECK (amount_paise <> 0),
    balance_after_paise BIGINT       NOT NULL,
    reference_key       VARCHAR(100) NOT NULL UNIQUE,
    payment_id          BIGINT,
    description         VARCHAR(255),
    created_at          TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_wallet_tx_wallet ON wallet_transaction (wallet_id, id DESC);
