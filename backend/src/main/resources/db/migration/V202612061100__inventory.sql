CREATE TABLE inventory_lot (
                               lot_id BIGSERIAL PRIMARY KEY,
                               seller_id BIGINT NOT NULL,
                               product_name VARCHAR(100) NOT NULL,
                               grade VARCHAR(50) NOT NULL,
                               total_quantity NUMERIC(12,3) NOT NULL,
                               available_quantity NUMERIC(12,3) NOT NULL,
                               warehouse_location VARCHAR(255),
                               status VARCHAR(50) NOT NULL,
                               created_at TIMESTAMP,
                               updated_at TIMESTAMP
);

CREATE TABLE stock_movement (
                                movement_id BIGSERIAL PRIMARY KEY,
                                lot_id BIGINT NOT NULL,
                                movement_type VARCHAR(30) NOT NULL,
                                quantity NUMERIC(12,3) NOT NULL,
                                reason VARCHAR(255),
                                performed_by BIGINT,
                                created_at TIMESTAMP,
                                CONSTRAINT fk_stock_movement_lot
                                    FOREIGN KEY (lot_id)
                                        REFERENCES inventory_lot(lot_id)
);