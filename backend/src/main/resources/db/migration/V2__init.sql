
-- V2: Align the users table with the User entity and JPA column names.

ALTER TABLE users RENAME COLUMN id TO user_id;
ALTER TABLE users RENAME COLUMN name TO full_name;
ALTER TABLE users RENAME COLUMN password_hash TO password;
ALTER TABLE users RENAME COLUMN phone TO phone_number;

ALTER TABLE users ALTER COLUMN full_name TYPE VARCHAR(150);
ALTER TABLE users ALTER COLUMN password TYPE VARCHAR(255);
ALTER TABLE users ALTER COLUMN phone_number TYPE VARCHAR(20);
ALTER TABLE users ALTER COLUMN role TYPE VARCHAR(30);

ALTER TABLE users ADD COLUMN email VARCHAR(255);
ALTER TABLE users ADD COLUMN trader_type VARCHAR(30);
ALTER TABLE users ADD COLUMN status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE';
ALTER TABLE users ADD COLUMN updated_at TIMESTAMP;

-- Backfill required columns for rows created before the User module columns existed.
UPDATE users
SET email = LOWER(username) || '@legacy.local'
WHERE email IS NULL;

UPDATE users
SET phone_number = '#' || user_id::TEXT
WHERE phone_number IS NULL;

UPDATE users
SET updated_at = created_at
WHERE updated_at IS NULL;

ALTER TABLE users ALTER COLUMN email SET NOT NULL;
ALTER TABLE users ALTER COLUMN phone_number SET NOT NULL;
ALTER TABLE users ALTER COLUMN updated_at SET NOT NULL;
ALTER TABLE users ALTER COLUMN status SET DEFAULT 'PENDING';

ALTER TABLE users ADD CONSTRAINT uk_users_email UNIQUE (email);
ALTER TABLE users ADD CONSTRAINT uk_users_phone_number UNIQUE (phone_number);

CREATE UNIQUE INDEX uk_users_email_lower ON users (LOWER(email));
CREATE UNIQUE INDEX uk_users_username_lower ON users (LOWER(username));
