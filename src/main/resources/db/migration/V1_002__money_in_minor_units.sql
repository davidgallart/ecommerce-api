ALTER TABLE products ALTER COLUMN price TYPE bigint USING round(price * 100)::bigint;
ALTER TABLE products ADD CONSTRAINT products_price_check CHECK (price >= 0);

ALTER TABLE orders ALTER COLUMN total_amount TYPE bigint USING round(total_amount * 100)::bigint;
ALTER TABLE orders ADD CONSTRAINT orders_total_amount_check CHECK (total_amount >= 0);

ALTER TABLE order_items ALTER COLUMN unit_price TYPE bigint USING round(unit_price * 100)::bigint;
ALTER TABLE order_items ALTER COLUMN line_total TYPE bigint USING round(line_total * 100)::bigint;
ALTER TABLE order_items ADD CONSTRAINT order_items_unit_price_check CHECK (unit_price >= 0);
ALTER TABLE order_items ADD CONSTRAINT order_items_line_total_check CHECK (line_total >= 0);

ALTER TABLE payments ALTER COLUMN amount TYPE bigint USING round(amount * 100)::bigint;
ALTER TABLE payments ADD CONSTRAINT payments_amount_check CHECK (amount >= 0);
ALTER TABLE payments ADD COLUMN currency varchar(10);
UPDATE payments p SET currency = o.currency FROM orders o WHERE o.id = p.order_id;
ALTER TABLE payments ALTER COLUMN currency SET NOT NULL;
