-- Create default admin user for initial system setup
-- This migration creates the first administrator account

INSERT INTO users (
    id,
    email,
    password,
    first_name,
    last_name,
    status,
    version,
    created_at,
    updated_at
) VALUES (
    '00000000-0000-0000-0000-000000000001',
    'admin@taskgo.com',
    '$2a$12$MY2U7QX8vgW6X17U6Wm9reQGYYcutK2g1VgmePgwkbmWBiSIphTNK', -- password: AnotherUserP@ssw0rd!2024 (BCrypt 12 rounds)
    'System',
    'Administrator',
    'ACTIVE',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Assign admin role to the default admin user
INSERT INTO user_roles (user_id, role) VALUES (
    '00000000-0000-0000-0000-000000000001',
    'ADMIN'
);
