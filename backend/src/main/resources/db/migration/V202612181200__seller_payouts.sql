-- Where a seller wants to receive money. Gateway ids are filled in on the first withdrawal.
CREATE TABLE seller_payout_account (
    id                      BIGSERIAL PRIMARY KEY,
    seller_id               BIGINT       NOT NULL UNIQUE REFERENCES users (user_id),
    method                  VARCHAR(10)  NOT NULL,
    account_holder          VARCHAR(120) NOT NULL,
    account_number          VARCHAR(30),
    ifsc                    VARCHAR(15),
    upi_id                  VARCHAR(80),
    gateway_contact_id      VARCHAR(60),
    gateway_fund_account_id VARCHAR(60),
    created_at              TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at              TIMESTAMP    NOT NULL DEFAULT now()
);

-- One row per cash-out the seller asks for. The wallet is debited when the row is created.
CREATE TABLE withdrawal (
    id                BIGSERIAL PRIMARY KEY,
    seller_id         BIGINT       NOT NULL REFERENCES users (user_id),
    amount_paise      BIGINT       NOT NULL CHECK (amount_paise > 0),
    status            VARCHAR(20)  NOT NULL,
    method            VARCHAR(10)  NOT NULL,
    destination       VARCHAR(80)  NOT NULL,
    gateway_payout_id VARCHAR(60),
    utr               VARCHAR(60),
    failure_reason    VARCHAR(255),
    created_at        TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at        TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_withdrawal_seller ON withdrawal (seller_id, id DESC);
CREATE INDEX idx_withdrawal_status ON withdrawal (status, updated_at);
CREATE UNIQUE INDEX idx_withdrawal_gateway_payout ON withdrawal (gateway_payout_id) WHERE gateway_payout_id IS NOT NULL;
