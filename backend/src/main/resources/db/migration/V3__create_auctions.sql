CREATE TABLE auctions (
    auction_id          BIGSERIAL PRIMARY KEY,
    lot_id              BIGINT        NOT NULL REFERENCES lot (id),
    auctioneer_id       BIGINT        NOT NULL REFERENCES users (user_id),
    starting_price      NUMERIC(12,2) NOT NULL CHECK (starting_price > 0),
    current_highest_bid NUMERIC(12,2),
    start_time          TIMESTAMP     NOT NULL,
    end_time            TIMESTAMP     NOT NULL,
    status              VARCHAR(20)   NOT NULL DEFAULT 'SCHEDULED'
                                      CHECK (status IN ('SCHEDULED', 'LIVE', 'COMPLETED', 'CANCELLED')),
    created_at          TIMESTAMP     NOT NULL DEFAULT now(),
    updated_at          TIMESTAMP     NOT NULL DEFAULT now(),
    CONSTRAINT ck_auctions_time_range CHECK (end_time > start_time)
);

CREATE INDEX idx_auctions_lot ON auctions (lot_id);
CREATE INDEX idx_auctions_auctioneer ON auctions (auctioneer_id);
CREATE INDEX idx_auctions_status_start_time ON auctions (status, start_time);
