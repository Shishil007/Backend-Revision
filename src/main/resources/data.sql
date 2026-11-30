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

-- Seed orders for Alice (idempotent)
INSERT INTO orders (product_name, user_id)
SELECT 'Keyboard', u.id
FROM users u
WHERE u.email = 'alice@example.com'
  AND NOT EXISTS (
      SELECT 1
      FROM orders o
      WHERE o.user_id = u.id
        AND o.product_name = 'Keyboard'
  );

INSERT INTO orders (product_name, user_id)
SELECT 'Mouse', u.id
FROM users u
WHERE u.email = 'alice@example.com'
  AND NOT EXISTS (
      SELECT 1
      FROM orders o
      WHERE o.user_id = u.id
        AND o.product_name = 'Mouse'
  );

-- Seed orders for Bob (idempotent)
INSERT INTO orders (product_name, user_id)
SELECT 'Laptop', u.id
FROM users u
WHERE u.email = 'bob@example.com'
  AND NOT EXISTS (
      SELECT 1
      FROM orders o
      WHERE o.user_id = u.id
        AND o.product_name = 'Laptop'
  );

INSERT INTO orders (product_name, user_id)
SELECT 'Monitor', u.id
FROM users u
WHERE u.email = 'bob@example.com'
  AND NOT EXISTS (
      SELECT 1
      FROM orders o
      WHERE o.user_id = u.id
        AND o.product_name = 'Monitor'
  );

-- Seed orders for Charlie (idempotent)
INSERT INTO orders (product_name, user_id)
SELECT 'Headphones', u.id
FROM users u
WHERE u.email = 'charlie@example.com'
  AND NOT EXISTS (
      SELECT 1
      FROM orders o
      WHERE o.user_id = u.id
        AND o.product_name = 'Headphones'
  );
