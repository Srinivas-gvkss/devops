-- =============================================================================
-- IT Support Ticketing System - Database Migration V4
-- Backup existing data and migrate ticket categories to match mockup
-- =============================================================================

-- Step 1: Create backup tables for existing data
-- =============================================================================

-- Backup tickets table
CREATE TABLE IF NOT EXISTS tickets_backup_v4 AS 
SELECT * FROM tickets;

-- Backup category distribution for analysis
CREATE TABLE IF NOT EXISTS category_distribution_backup_v4 AS
SELECT 
    category,
    sub_category,
    COUNT(*) as ticket_count,
    MIN(created_at) as first_ticket,
    MAX(created_at) as last_ticket
FROM tickets 
GROUP BY category, sub_category
ORDER BY category, sub_category;

-- Create migration log table
CREATE TABLE IF NOT EXISTS category_migration_log_v4 (
    id BIGSERIAL PRIMARY KEY,
    migration_step VARCHAR(100) NOT NULL,
    old_category VARCHAR(50),
    new_category VARCHAR(50),
    old_subcategory VARCHAR(100),
    new_subcategory VARCHAR(100),
    tickets_affected INTEGER,
    migration_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notes TEXT
);

-- Step 2: Create category mapping table
-- =============================================================================

CREATE TABLE IF NOT EXISTS category_migration_mapping_v4 (
    old_category VARCHAR(50) PRIMARY KEY,
    new_category VARCHAR(50) NOT NULL,
    migration_strategy VARCHAR(50) NOT NULL,
    migration_notes TEXT
);

-- Insert mapping rules based on analysis
INSERT INTO category_migration_mapping_v4 (old_category, new_category, migration_strategy, migration_notes) VALUES
('IT_SUPPORT', 'INFRASTRUCTURE', 'DIRECT_RENAME', 'Direct rename - IT Support becomes IT Infrastructure'),
('HARDWARE', 'APPLICATIONS', 'COMPLETE_REPLACE', 'Complete subcategory replacement - Hardware becomes IT Applications'),
('NETWORK', 'NETWORK', 'NO_CHANGE', 'No change needed - already matches mockup'),
('SECURITY', 'SECURITY', 'NO_CHANGE', 'No change needed - already matches mockup'),
('SAP_SUPPORT', 'SAP', 'DIRECT_RENAME', 'Direct rename - SAP Support becomes SAP Related'),
('HR_SUPPORT', 'APPLICATIONS', 'MERGE', 'Merge into Applications - HR services become business applications'),
('FACILITIES', 'INFRASTRUCTURE', 'MERGE', 'Merge into Infrastructure - Facilities become infrastructure issues'),
('GENERAL_INQUIRY', 'APPLICATIONS', 'MERGE', 'Merge into Applications - General inquiries become business applications')
ON CONFLICT (old_category) DO NOTHING;

-- Step 3: Create subcategory mapping table
-- =============================================================================

CREATE TABLE IF NOT EXISTS subcategory_migration_mapping_v4 (
    old_category VARCHAR(50),
    old_subcategory VARCHAR(100),
    new_category VARCHAR(50),
    new_subcategory VARCHAR(100),
    migration_strategy VARCHAR(50),
    migration_notes TEXT
);

-- Insert subcategory mapping rules
INSERT INTO subcategory_migration_mapping_v4 VALUES
-- INFRASTRUCTURE subcategories (from IT_SUPPORT)
('IT_SUPPORT', 'laptop-desktop', 'INFRASTRUCTURE', 'laptop', 'RENAME', 'Rename laptop-desktop to laptop'),
('IT_SUPPORT', 'monitor', 'INFRASTRUCTURE', 'monitor', 'KEEP', 'Keep monitor as is'),
('IT_SUPPORT', 'printer', 'INFRASTRUCTURE', 'printer', 'KEEP', 'Keep printer as is'),
('IT_SUPPORT', 'scanner', 'INFRASTRUCTURE', 'scanner', 'KEEP', 'Keep scanner as is'),
('IT_SUPPORT', 'other-hardware', 'INFRASTRUCTURE', 'other-hardware', 'KEEP', 'Keep other-hardware as is'),

-- APPLICATIONS subcategories (from HARDWARE - complete replacement)
('HARDWARE', 'laptop-issues', 'APPLICATIONS', 'other-apps', 'MAP_TO_OTHER', 'Map hardware issues to other applications'),
('HARDWARE', 'desktop-issues', 'APPLICATIONS', 'other-apps', 'MAP_TO_OTHER', 'Map hardware issues to other applications'),
('HARDWARE', 'server-issues', 'APPLICATIONS', 'other-apps', 'MAP_TO_OTHER', 'Map hardware issues to other applications'),
('HARDWARE', 'peripherals', 'APPLICATIONS', 'other-apps', 'MAP_TO_OTHER', 'Map hardware issues to other applications'),

-- NETWORK subcategories (update existing)
('NETWORK', 'system-network', 'NETWORK', 'system-network', 'KEEP', 'Keep system-network as is'),
('NETWORK', 'isp-connectivity', 'NETWORK', 'isp', 'RENAME', 'Rename isp-connectivity to isp'),
('NETWORK', 'wifi-auth', 'NETWORK', 'connectivity', 'RENAME', 'Rename wifi-auth to connectivity'),
('NETWORK', 'bandwidth', 'NETWORK', 'connectivity', 'MAP_TO_CONNECTIVITY', 'Map bandwidth to connectivity'),

-- SECURITY subcategories (remove login-issues)
('SECURITY', 'access-control', 'SECURITY', 'access-control', 'KEEP', 'Keep access-control as is'),
('SECURITY', 'security-breach', 'SECURITY', 'security-breach', 'KEEP', 'Keep security-breach as is'),
('SECURITY', 'data-security', 'SECURITY', 'data-security', 'KEEP', 'Keep data-security as is'),
('SECURITY', 'login-issues', 'SECURITY', 'access-control', 'MAP_TO_ACCESS_CONTROL', 'Map login-issues to access-control'),

-- SAP subcategories (keep all)
('SAP_SUPPORT', 'mm', 'SAP', 'mm', 'KEEP', 'Keep mm as is'),
('SAP_SUPPORT', 'fico', 'SAP', 'fico', 'KEEP', 'Keep fico as is'),
('SAP_SUPPORT', 'technical', 'SAP', 'technical', 'KEEP', 'Keep technical as is'),
('SAP_SUPPORT', 'functional', 'SAP', 'functional', 'KEEP', 'Keep functional as is'),

-- HR_SUPPORT subcategories (map to applications)
('HR_SUPPORT', 'employee-services', 'APPLICATIONS', 'hrms', 'MAP_TO_HRMS', 'Map employee services to HRMS'),
('HR_SUPPORT', 'policies', 'APPLICATIONS', 'hrms', 'MAP_TO_HRMS', 'Map policies to HRMS'),
('HR_SUPPORT', 'benefits', 'APPLICATIONS', 'hrms', 'MAP_TO_HRMS', 'Map benefits to HRMS'),
('HR_SUPPORT', 'training', 'APPLICATIONS', 'hrms', 'MAP_TO_HRMS', 'Map training to HRMS'),

-- FACILITIES subcategories (map to infrastructure)
('FACILITIES', 'office-equipment', 'INFRASTRUCTURE', 'other-hardware', 'MAP_TO_OTHER_HARDWARE', 'Map office equipment to other hardware'),
('FACILITIES', 'workspace', 'INFRASTRUCTURE', 'other-hardware', 'MAP_TO_OTHER_HARDWARE', 'Map workspace to other hardware'),
('FACILITIES', 'maintenance', 'INFRASTRUCTURE', 'other-hardware', 'MAP_TO_OTHER_HARDWARE', 'Map maintenance to other hardware'),
('FACILITIES', 'utilities', 'INFRASTRUCTURE', 'other-hardware', 'MAP_TO_OTHER_HARDWARE', 'Map utilities to other hardware'),

-- GENERAL_INQUIRY subcategories (map to applications)
('GENERAL_INQUIRY', 'information', 'APPLICATIONS', 'other-apps', 'MAP_TO_OTHER_APPS', 'Map information requests to other applications'),
('GENERAL_INQUIRY', 'guidance', 'APPLICATIONS', 'other-apps', 'MAP_TO_OTHER_APPS', 'Map guidance to other applications'),
('GENERAL_INQUIRY', 'feedback', 'APPLICATIONS', 'other-apps', 'MAP_TO_OTHER_APPS', 'Map feedback to other applications'),
('GENERAL_INQUIRY', 'other', 'APPLICATIONS', 'other-apps', 'MAP_TO_OTHER_APPS', 'Map other inquiries to other applications');

-- Step 4: Log current state before migration
-- =============================================================================

INSERT INTO category_migration_log_v4 (migration_step, tickets_affected, notes)
SELECT 
    'PRE_MIGRATION_COUNT',
    COUNT(*),
    'Total tickets before migration: ' || COUNT(*)
FROM tickets;

INSERT INTO category_migration_log_v4 (migration_step, old_category, tickets_affected, notes)
SELECT 
    'PRE_MIGRATION_BY_CATEGORY',
    category,
    COUNT(*),
    'Tickets in category ' || category || ' before migration'
FROM tickets 
GROUP BY category
ORDER BY category;

-- Step 5: Perform the actual migration
-- =============================================================================

-- Update categories based on mapping
UPDATE tickets 
SET category = cmm.new_category,
    updated_at = CURRENT_TIMESTAMP
FROM category_migration_mapping_v4 cmm
WHERE tickets.category = cmm.old_category;

-- Log category updates
INSERT INTO category_migration_log_v4 (migration_step, old_category, new_category, tickets_affected, notes)
SELECT 
    'CATEGORY_UPDATE',
    cmm.old_category,
    cmm.new_category,
    COUNT(*),
    'Updated ' || COUNT(*) || ' tickets from ' || cmm.old_category || ' to ' || cmm.new_category
FROM tickets t
JOIN category_migration_mapping_v4 cmm ON t.category = cmm.new_category
GROUP BY cmm.old_category, cmm.new_category;

-- Update subcategories based on mapping
UPDATE tickets 
SET sub_category = smm.new_subcategory,
    updated_at = CURRENT_TIMESTAMP
FROM subcategory_migration_mapping_v4 smm
WHERE tickets.category = smm.new_category 
  AND tickets.sub_category = smm.old_subcategory;

-- Log subcategory updates
INSERT INTO category_migration_log_v4 (migration_step, old_category, new_category, old_subcategory, new_subcategory, tickets_affected, notes)
SELECT 
    'SUBCATEGORY_UPDATE',
    smm.old_category,
    smm.new_category,
    smm.old_subcategory,
    smm.new_subcategory,
    COUNT(*),
    'Updated ' || COUNT(*) || ' tickets subcategory from ' || smm.old_subcategory || ' to ' || smm.new_subcategory
FROM tickets t
JOIN subcategory_migration_mapping_v4 smm ON t.category = smm.new_category AND t.sub_category = smm.new_subcategory
GROUP BY smm.old_category, smm.new_category, smm.old_subcategory, smm.new_subcategory;

-- Step 6: Log final state after migration
-- =============================================================================

INSERT INTO category_migration_log_v4 (migration_step, tickets_affected, notes)
SELECT 
    'POST_MIGRATION_COUNT',
    COUNT(*),
    'Total tickets after migration: ' || COUNT(*)
FROM tickets;

INSERT INTO category_migration_log_v4 (migration_step, new_category, tickets_affected, notes)
SELECT 
    'POST_MIGRATION_BY_CATEGORY',
    category,
    COUNT(*),
    'Tickets in category ' || category || ' after migration'
FROM tickets 
GROUP BY category
ORDER BY category;

-- Step 7: Create validation queries
-- =============================================================================

-- Create view for migration validation
CREATE OR REPLACE VIEW migration_validation_v4 AS
SELECT 
    'Category Distribution' as validation_type,
    category as value,
    COUNT(*) as count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets), 2) as percentage
FROM tickets 
GROUP BY category
UNION ALL
SELECT 
    'Subcategory Distribution' as validation_type,
    category || ' - ' || sub_category as value,
    COUNT(*) as count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets), 2) as percentage
FROM tickets 
GROUP BY category, sub_category
ORDER BY validation_type, count DESC;

-- Add comments for documentation
COMMENT ON TABLE tickets_backup_v4 IS 'Backup of tickets table before category migration V4';
COMMENT ON TABLE category_distribution_backup_v4 IS 'Backup of category distribution before migration V4';
COMMENT ON TABLE category_migration_log_v4 IS 'Log of all migration steps and changes for V4';
COMMENT ON TABLE category_migration_mapping_v4 IS 'Mapping rules for category migration V4';
COMMENT ON TABLE subcategory_migration_mapping_v4 IS 'Mapping rules for subcategory migration V4';
COMMENT ON VIEW migration_validation_v4 IS 'Validation view showing current category and subcategory distribution after migration V4';
