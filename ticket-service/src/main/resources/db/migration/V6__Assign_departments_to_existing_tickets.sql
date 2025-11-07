-- =============================================================================
-- IT Support Ticketing System - Database Migration V6
-- Assign departments to existing tickets based on category
-- =============================================================================
-- 
-- This migration assigns departments to tickets that currently have NULL department_id
-- Based on category-to-department routing rules:
--   APPLICATIONS    -> Application Support (APP_SUPPORT, id=2)
--   NETWORK         -> IT Infrastructure (IT_INFRA, id=1)
--   INFRASTRUCTURE  -> IT Infrastructure (IT_INFRA, id=1)
--   SECURITY        -> Security Team (SECURITY, id=3)
--   SAP             -> SAP Support (SAP_SUPPORT, id=4)
--   (Unmapped)      -> General IT Support (GENERAL_IT, id=10)
--
-- This script is idempotent - safe to run multiple times
-- =============================================================================

BEGIN;

-- Create a temporary table for category-to-department mapping
CREATE TEMP TABLE category_department_mapping (
    category VARCHAR(50) PRIMARY KEY,
    department_id BIGINT NOT NULL
);

-- Insert category-to-department mappings based on actual department IDs
-- Only includes categories that exist in TicketCategory enum
INSERT INTO category_department_mapping (category, department_id) VALUES
    ('APPLICATIONS', 2),    -- Application Support (APP_SUPPORT)
    ('NETWORK', 1),         -- IT Infrastructure (IT_INFRA)
    ('INFRASTRUCTURE', 1),  -- IT Infrastructure (IT_INFRA)
    ('SECURITY', 3),       -- Security Team (SECURITY)
    ('SAP', 4);            -- SAP Support (SAP_SUPPORT)

-- Update tickets with department based on category
UPDATE tickets t
SET department_id = cdm.department_id
FROM category_department_mapping cdm
WHERE t.category = cdm.category
  AND t.department_id IS NULL;

-- For tickets with no matching category, assign to General IT Support
UPDATE tickets
SET department_id = 10  -- General IT Support
WHERE department_id IS NULL
  AND category NOT IN ('APPLICATIONS', 'NETWORK', 'INFRASTRUCTURE', 'SECURITY', 'SAP');

-- Fix ticket titles that contain old category names (HR_SUPPORT, FACILITIES, etc.)
-- Update titles to match current category and subcategory
UPDATE tickets
SET title = CASE 
    -- Fix HR_SUPPORT legacy titles
    WHEN title LIKE '%- HR_SUPPORT' AND category = 'APPLICATIONS' THEN 
        COALESCE(sub_category, 'other-apps') || ' - APPLICATIONS'
    -- Fix FACILITIES legacy titles
    WHEN title LIKE '%- FACILITIES' AND category = 'INFRASTRUCTURE' THEN 
        COALESCE(sub_category, 'other-hardware') || ' - INFRASTRUCTURE'
    -- Fix GENERAL_INQUIRY legacy titles
    WHEN title LIKE '%- GENERAL_INQUIRY' AND category = 'APPLICATIONS' THEN 
        COALESCE(sub_category, 'other-apps') || ' - APPLICATIONS'
    -- Fix IT_SUPPORT legacy titles
    WHEN title LIKE '%- IT_SUPPORT' AND category = 'INFRASTRUCTURE' THEN 
        COALESCE(sub_category, 'other-hardware') || ' - INFRASTRUCTURE'
    ELSE title
END
WHERE title LIKE '%- HR_SUPPORT'
   OR title LIKE '%- FACILITIES'
   OR title LIKE '%- GENERAL_INQUIRY'
   OR title LIKE '%- IT_SUPPORT';

-- Log the results
DO $$
DECLARE
    updated_count INTEGER;
    unassigned_count INTEGER;
BEGIN
    SELECT COUNT(*) INTO updated_count
    FROM tickets
    WHERE department_id IS NOT NULL;
    
    SELECT COUNT(*) INTO unassigned_count
    FROM tickets
    WHERE department_id IS NULL;
    
    RAISE NOTICE 'Department assignment completed. Assigned: %, Unassigned: %', updated_count, unassigned_count;
END $$;

-- Verify results
SELECT 
    t.category,
    t.department_id,
    CASE 
        WHEN t.department_id = 1 THEN 'IT Infrastructure'
        WHEN t.department_id = 2 THEN 'Application Support'
        WHEN t.department_id = 3 THEN 'Security Team'
        WHEN t.department_id = 4 THEN 'SAP Support'
        WHEN t.department_id = 5 THEN 'General Support'
        WHEN t.department_id = 10 THEN 'General IT Support'
        WHEN t.department_id = 11 THEN 'Database Administration'
        WHEN t.department_id = 12 THEN 'Dummy Application Support'
        ELSE 'Unknown'
    END as department_name,
    COUNT(*) as ticket_count
FROM tickets t
GROUP BY t.category, t.department_id
ORDER BY t.category, t.department_id;

-- Ensure no tickets remain unassigned
DO $$
DECLARE
    unassigned_count INTEGER;
BEGIN
    SELECT COUNT(*) INTO unassigned_count
    FROM tickets
    WHERE department_id IS NULL;
    
    IF unassigned_count > 0 THEN
        RAISE WARNING 'There are still % tickets without department assignment', unassigned_count;
    ELSE
        RAISE NOTICE 'All tickets have been assigned to departments';
    END IF;
END $$;

COMMIT;

-- Add index on department_id for better query performance
CREATE INDEX IF NOT EXISTS idx_tickets_department_id ON tickets(department_id);

-- Add comment to column
COMMENT ON COLUMN tickets.department_id IS 'Department responsible for handling this ticket. Assigned automatically based on category.';

