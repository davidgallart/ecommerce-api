CREATE UNIQUE INDEX ux_payments_order_success ON payments (order_id) WHERE status = 'SUCCESS';
