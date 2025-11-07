-- =============================================================================
-- IT Support Ticketing System - Database Migration V11
-- Update existing department codes and add new departments (idempotent)
-- Changes:
--   - APP_SUPPORT           -> APPS
--   - SECURITY              -> SECURITY_SUPPORT
--   - Add NETWORK_SUPPORT   (new department)
--   - Add PARTNERS_SUPPORT  (new department)
--   - Add THIRD_PARTY_SUPPORT (new department)
-- Notes:
--   - Uses UPSERT (ON CONFLICT) for inserts
--   - Updates are conditional and safe to re-run
-- =============================================================================

-- 1) Update existing department codes to new canonical values
UPDATE departments
SET code = 'APPS'
WHERE code = 'APP_SUPPORT';

UPDATE departments
SET code = 'SECURITY_SUPPORT'
WHERE code = 'SECURITY';

-- 2) Insert new departments if they do not already exist
INSERT INTO departments (
    name, code, description, department_type, is_active,
    contact_email, contact_phone, location, created_at, updated_at
) VALUES (
    'Network Support',
    'NETWORK_SUPPORT',
    'Network infrastructure and connectivity support',
    'NETWORK',
    TRUE,
    'network-support@company.com',
    '+1-555-0105',
    'Building B, Floor 3',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
)
ON CONFLICT (code) DO NOTHING;

INSERT INTO departments (
    name, code, description, department_type, is_active,
    contact_email, contact_phone, location, created_at, updated_at
) VALUES (
    'Partners',
    'PARTNERS_SUPPORT',
    'Partner provided systems and services',
    'GENERAL_IT',
    TRUE,
    'partners@company.com',
    '+1-555-0106',
    'Building C, Floor 1',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
)
ON CONFLICT (code) DO NOTHING;

INSERT INTO departments (
    name, code, description, department_type, is_active,
    contact_email, contact_phone, location, created_at, updated_at
) VALUES (
    '3rd Party Systems',
    'THIRD_PARTY_SUPPORT',
    'Systems and services purchased from third party',
    'GENERAL_IT',
    TRUE,
    'third-party@company.com',
    '+1-555-0107',
    'Building C, Floor 2',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
)
ON CONFLICT (code) DO NOTHING;

-- 3) Optional: ensure updated rows keep is_active=true (only if they exist)
UPDATE departments SET is_active = TRUE WHERE code IN (
    'APPS', 'SECURITY_SUPPORT', 'NETWORK_SUPPORT', 'PARTNERS_SUPPORT', 'THIRD_PARTY_SUPPORT'
);

-- 4) Comment for auditing
COMMENT ON TABLE departments IS 'Organizational departments for ticket routing and management (updated V11)';


