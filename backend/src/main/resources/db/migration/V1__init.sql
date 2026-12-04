-- Phase 1 schema: users, auction, price, lots (tons), bids, visits, billing.
-- NEVER edit this file after it is pushed. Add V2__..., V3__... for changes.

CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    username      VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL,   -- ADMIN, AUCTIONEER, TRADER, OWNER
    phone         VARCHAR(20),
    created_at    TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE TABLE auction (
    id           BIGSERIAL PRIMARY KEY,
    auction_date DATE        NOT NULL,
    status       VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED'  -- SCHEDULED, OPEN, CLOSED
);

CREATE TABLE price_entry (
    id          BIGSERIAL PRIMARY KEY,
    auction_id  BIGINT        NOT NULL UNIQUE REFERENCES auction (id),
    open_price  NUMERIC(12,2) NOT NULL,
    close_price NUMERIC(12,2)
);

CREATE TABLE lot (
    id         BIGSERIAL PRIMARY KEY,
    auction_id BIGINT        NOT NULL REFERENCES auction (id),
    grade      VARCHAR(30),
    tons       NUMERIC(10,3) NOT NULL
);

CREATE TABLE bid (
    id            BIGSERIAL PRIMARY KEY,
    lot_id        BIGINT        NOT NULL REFERENCES lot (id),
    trader_id     BIGINT        NOT NULL REFERENCES users (id),
    amount_per_kg NUMERIC(12,2) NOT NULL,
    created_at    TIMESTAMP     NOT NULL DEFAULT now()
);

CREATE TABLE visit_record (
    id            BIGSERIAL PRIMARY KEY,
    auction_id    BIGINT    NOT NULL REFERENCES auction (id),
    user_id       BIGINT    NOT NULL REFERENCES users (id),
    checked_in_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE bill (
    id           BIGSERIAL PRIMARY KEY,
    lot_id       BIGINT        NOT NULL UNIQUE REFERENCES lot (id),
    trader_id    BIGINT        NOT NULL REFERENCES users (id),
    total_amount NUMERIC(14,2) NOT NULL,
    status       VARCHAR(20)   NOT NULL DEFAULT 'UNPAID',  -- UNPAID, PAID
    created_at   TIMESTAMP     NOT NULL DEFAULT now()
);

CREATE INDEX idx_lot_auction   ON lot (auction_id);
CREATE INDEX idx_bid_lot       ON bid (lot_id);
CREATE INDEX idx_bid_trader    ON bid (trader_id);
CREATE INDEX idx_visit_auction ON visit_record (auction_id);
CREATE INDEX idx_bill_trader   ON bill (trader_id);


V202612041500__price_entry_add_price_date.sql


ALTER TABLE price_entry ADD COLUMN price_date DATE NOT NULL DEFAULT CURRENT_DATE;
ALTER TABLE price_entry ALTER COLUMN price_date DROP DEFAULT;
ALTER TABLE price_entry ADD CONSTRAINT uq_price_entry_date UNIQUE (price_date);
ALTER TABLE price_entry ALTER COLUMN auction_id DROP NOT NULL;
ALTER TABLE price_entry DROP CONSTRAINT price_entry_auction_id_key;