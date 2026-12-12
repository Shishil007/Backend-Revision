-- Seed users (idempotent)
-- Passwords are BCrypt hashes: Alice is ADMIN, Bob and Charlie are USER
INSERT INTO users (name, email, password, role)
SELECT 'Alice', 'alice@example.com', '$2a$10$ZXEPX9m888W/crRFZYtplOx5l000NSMe2Rc9RjHm1C/DiPUwe4fKG', 'ADMIN'
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'alice@example.com'
);

INSERT INTO users (name, email, password, role)
SELECT 'Bob', 'bob@example.com', '$2a$10$AUAS0xhbzjQE8vrxBP5fqeJwATI/E6LTOO4efykxnQKmGNHO/kY1u', 'USER'
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'bob@example.com'
);

INSERT INTO users (name, email, password, role)
SELECT 'Charlie', 'charlie@example.com', '$2a$10$AUAS0xhbzjQE8vrxBP5fqeJwATI/E6LTOO4efykxnQKmGNHO/kY1u', 'USER'
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE email = 'charlie@example.com'
);

-- Rows created before the password/role columns existed have NULLs: fill them in
UPDATE users
SET password = '$2a$10$ZXEPX9m888W/crRFZYtplOx5l000NSMe2Rc9RjHm1C/DiPUwe4fKG', role = 'ADMIN'
WHERE email = 'alice@example.com' AND (password IS NULL OR role IS NULL);

UPDATE users
SET password = '$2a$10$AUAS0xhbzjQE8vrxBP5fqeJwATI/E6LTOO4efykxnQKmGNHO/kY1u', role = 'USER'
WHERE email IN ('bob@example.com', 'charlie@example.com') AND (password IS NULL OR role IS NULL);

-- Seed products (idempotent)
INSERT INTO products (product_name, category, description, stock, price, active, created_at, updated_at)
SELECT 'Keyboard', 'Electronics', 'Mechanical keyboard', 50, 2499.00, true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE product_name = 'Keyboard');

INSERT INTO products (product_name, category, description, stock, price, active, created_at, updated_at)
SELECT 'Mouse', 'Electronics', 'Wireless mouse', 100, 799.00, true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE product_name = 'Mouse');

INSERT INTO products (product_name, category, description, stock, price, active, created_at, updated_at)
SELECT 'Laptop', 'Electronics', '14 inch laptop', 20, 55999.00, true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE product_name = 'Laptop');

INSERT INTO products (product_name, category, description, stock, price, active, created_at, updated_at)
SELECT 'Monitor', 'Electronics', '27 inch 4K monitor', 15, 18999.00, true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE product_name = 'Monitor');

INSERT INTO products (product_name, category, description, stock, price, active, created_at, updated_at)
SELECT 'Headphones', 'Audio', 'Noise cancelling headphones', 30, 7999.00, true, now(), now()
WHERE NOT EXISTS (SELECT 1 FROM products WHERE product_name = 'Headphones');

-- Seed orders (idempotent): each order points to a product and snapshots its price
INSERT INTO orders (user_id, product_id, quantity, price_at_purchase)
SELECT u.id, p.id, 1, p.price
FROM users u, products p
WHERE u.email = 'alice@example.com' AND p.product_name = 'Keyboard'
  AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.user_id = u.id AND o.product_id = p.id);

INSERT INTO orders (user_id, product_id, quantity, price_at_purchase)
SELECT u.id, p.id, 2, p.price
FROM users u, products p
WHERE u.email = 'alice@example.com' AND p.product_name = 'Mouse'
  AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.user_id = u.id AND o.product_id = p.id);

INSERT INTO orders (user_id, product_id, quantity, price_at_purchase)
SELECT u.id, p.id, 1, p.price
FROM users u, products p
WHERE u.email = 'bob@example.com' AND p.product_name = 'Laptop'
  AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.user_id = u.id AND o.product_id = p.id);

INSERT INTO orders (user_id, product_id, quantity, price_at_purchase)
SELECT u.id, p.id, 2, p.price
FROM users u, products p
WHERE u.email = 'bob@example.com' AND p.product_name = 'Monitor'
  AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.user_id = u.id AND o.product_id = p.id);

INSERT INTO orders (user_id, product_id, quantity, price_at_purchase)
SELECT u.id, p.id, 1, p.price
FROM users u, products p
WHERE u.email = 'charlie@example.com' AND p.product_name = 'Headphones'
  AND NOT EXISTS (SELECT 1 FROM orders o WHERE o.user_id = u.id AND o.product_id = p.id);
