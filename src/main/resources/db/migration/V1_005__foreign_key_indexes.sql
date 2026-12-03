CREATE INDEX ix_orders_user_id ON orders (user_id);
CREATE INDEX ix_addresses_user_id ON addresses (user_id);
CREATE INDEX ix_order_items_order_id ON order_items (order_id);
CREATE INDEX ix_payments_order_id ON payments (order_id);
CREATE INDEX ix_products_category_id ON products (category_id);
CREATE UNIQUE INDEX ux_carts_user_id ON carts (user_id);
