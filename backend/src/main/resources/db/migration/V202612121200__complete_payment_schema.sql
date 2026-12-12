CREATE TABLE payment_order (
    id BIGSERIAL PRIMARY KEY,
    bill_id BIGINT NOT NULL REFERENCES bill(id),
    buyer_id BIGINT NOT NULL REFERENCES users(user_id),
    seller_id BIGINT NOT NULL REFERENCES users(user_id),
    amount NUMERIC(14,2) NOT NULL CHECK (amount > 0),
    razorpay_order_id VARCHAR(80) NOT NULL UNIQUE,
    razorpay_payment_id VARCHAR(80) UNIQUE,
    razorpay_qr_id VARCHAR(80) UNIQUE,
    status VARCHAR(20) NOT NULL DEFAULT 'CREATED',
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX idx_payment_order_bill ON payment_order(bill_id);
CREATE INDEX idx_payment_order_buyer_created ON payment_order(buyer_id, created_at DESC);
CREATE INDEX idx_payment_order_seller_created ON payment_order(seller_id, created_at DESC);

CREATE TABLE seller_payout_account (
    id BIGSERIAL PRIMARY KEY,
    seller_id BIGINT NOT NULL UNIQUE REFERENCES users(user_id),
    razorpay_contact_id VARCHAR(80) NOT NULL,
    razorpay_fund_account_id VARCHAR(80) NOT NULL,
    account_type VARCHAR(10) NOT NULL,
    account_mask VARCHAR(40),
    verified BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

ALTER TABLE seller_withdrawal
    ADD COLUMN razorpay_payout_id VARCHAR(80);
