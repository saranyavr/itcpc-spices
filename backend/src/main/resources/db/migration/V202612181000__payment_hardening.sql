-- Who owns the payment (needed for ownership checks) and the refund reference.
ALTER TABLE payments ADD COLUMN trader_id BIGINT;
ALTER TABLE payments ADD COLUMN gateway_refund_id VARCHAR(100);

UPDATE payments p
SET trader_id = b.trader_id
FROM bill b
WHERE b.id = p.bill_id;

-- If old test data has two PAID payments for one bill, keep the first and flag the rest,
-- otherwise the unique index below could not be created.
UPDATE payments
SET status = 'REFUND_REQUIRED'
WHERE status = 'PAID'
  AND id NOT IN (SELECT MIN(id) FROM payments WHERE status = 'PAID' GROUP BY bill_id);

-- Database-level guarantee: a bill can be settled by only one payment.
CREATE UNIQUE INDEX uq_payments_one_paid_per_bill ON payments (bill_id) WHERE status = 'PAID';
CREATE INDEX idx_payments_trader_id ON payments (trader_id);
