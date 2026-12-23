DROP INDEX IF EXISTS ux_orders_user_idempotency_key;
ALTER TABLE orders DROP COLUMN idempotency_key;
