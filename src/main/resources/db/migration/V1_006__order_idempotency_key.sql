ALTER TABLE orders ADD COLUMN idempotency_key varchar(100);
CREATE UNIQUE INDEX ux_orders_user_idempotency_key ON orders (user_id, idempotency_key);
