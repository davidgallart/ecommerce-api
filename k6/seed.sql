-- Datos para las pruebas de carga. Se puede ejecutar varias veces: no duplica y repone el stock.
-- Requiere que exista user1@demo.local (APP_SEED_DEMO_USERS=true): los usuarios loadtest copian su contraseña.

INSERT INTO categories (name, slug, description)
VALUES ('Load Test', 'load-test', 'Categoría para pruebas de carga')
ON CONFLICT (slug) DO NOTHING;

INSERT INTO products (id, name, slug, description, price, currency, stock, sku, active, category_id, created_at, updated_at)
SELECT gen_random_uuid(),
       'Producto carga ' || lpad(n::text, 3, '0'),
       'load-product-' || lpad(n::text, 3, '0'),
       'Producto para pruebas de carga',
       500 + (n * 37) % 9500,
       'EUR',
       1000000,
       'LOAD-' || lpad(n::text, 3, '0'),
       true,
       (SELECT id FROM categories WHERE slug = 'load-test'),
       now(),
       now()
FROM generate_series(1, 200) AS n
ON CONFLICT (sku) DO UPDATE SET stock = 1000000, active = true;

INSERT INTO users (id, email, password_hash, role, first_name, last_name, active)
SELECT gen_random_uuid(),
       'loadtest' || n || '@demo.local',
       (SELECT password_hash FROM users WHERE email = 'user1@demo.local'),
       'CUSTOMER',
       'Load',
       'Test' || n,
       true
FROM generate_series(1, 100) AS n
WHERE EXISTS (SELECT 1 FROM users WHERE email = 'user1@demo.local')
ON CONFLICT (email) DO NOTHING;

INSERT INTO carts (id, user_id)
SELECT gen_random_uuid(), u.id
FROM users u
WHERE u.email LIKE 'loadtest%@demo.local'
  AND NOT EXISTS (SELECT 1 FROM carts c WHERE c.user_id = u.id);

INSERT INTO addresses (id, user_id, full_name, street, city, postal_code, country, phone, is_default)
SELECT gen_random_uuid(), u.id, u.first_name || ' ' || u.last_name, 'Calle Falsa 123', 'Valencia', '46001', 'España', '600000000', true
FROM users u
WHERE u.email LIKE 'loadtest%@demo.local'
  AND NOT EXISTS (SELECT 1 FROM addresses a WHERE a.user_id = u.id);
