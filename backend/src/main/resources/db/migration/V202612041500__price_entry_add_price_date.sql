ALTER TABLE price_entry ADD COLUMN price_date DATE NOT NULL DEFAULT CURRENT_DATE;
ALTER TABLE price_entry ALTER COLUMN price_date DROP DEFAULT;
ALTER TABLE price_entry ADD CONSTRAINT uq_price_entry_date UNIQUE (price_date);
ALTER TABLE price_entry ALTER COLUMN auction_id DROP NOT NULL;
ALTER TABLE price_entry DROP CONSTRAINT price_entry_auction_id_key;