ALTER TABLE payments DROP COLUMN currency;
ALTER TABLE payments DROP CONSTRAINT payments_amount_check;
ALTER TABLE payments ALTER COLUMN amount TYPE numeric(10,2) USING amount / 100.0;

ALTER TABLE order_items DROP CONSTRAINT order_items_line_total_check;
ALTER TABLE order_items DROP CONSTRAINT order_items_unit_price_check;
ALTER TABLE order_items ALTER COLUMN line_total TYPE numeric(10,2) USING line_total / 100.0;
ALTER TABLE order_items ALTER COLUMN unit_price TYPE numeric(10,2) USING unit_price / 100.0;

ALTER TABLE orders DROP CONSTRAINT orders_total_amount_check;
ALTER TABLE orders ALTER COLUMN total_amount TYPE numeric(10,2) USING total_amount / 100.0;

ALTER TABLE products DROP CONSTRAINT products_price_check;
ALTER TABLE products ALTER COLUMN price TYPE numeric(10,2) USING price / 100.0;
