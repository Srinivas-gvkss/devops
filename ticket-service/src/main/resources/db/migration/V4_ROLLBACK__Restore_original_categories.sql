-- =============================================================================
-- IT Support Ticketing System - Database Migration V4 ROLLBACK
-- Restore original categories from backup in case of issues
-- =============================================================================

-- WARNING: This script will restore the original category structure
-- Only run this if you need to rollback the V4 migration
-- Make sure to backup current state before running this rollback

-- Step 1: Create backup of current state before rollback
-- =============================================================================

CREATE TABLE IF NOT EXISTS tickets_backup_before_rollback_v4 AS 
SELECT * FROM tickets;

-- Step 2: Log rollback start
-- =============================================================================

INSERT INTO category_migration_log_v4 (migration_step, tickets_affected, notes)
VALUES ('ROLLBACK_START', (SELECT COUNT(*) FROM tickets), 'Starting rollback of V4 migration');

-- Step 3: Restore original categories from backup
-- =============================================================================

-- Restore tickets table from backup
DROP TABLE IF EXISTS tickets;
CREATE TABLE tickets AS SELECT * FROM tickets_backup_v4;

-- Restore indexes
CREATE INDEX IF NOT EXISTS idx_tickets_created_by ON tickets(created_by);
CREATE INDEX IF NOT EXISTS idx_tickets_assigned_to ON tickets(assigned_to);
CREATE INDEX IF NOT EXISTS idx_tickets_status ON tickets(status);
CREATE INDEX IF NOT EXISTS idx_tickets_priority ON tickets(priority);
CREATE INDEX IF NOT EXISTS idx_tickets_category ON tickets(category);
CREATE INDEX IF NOT EXISTS idx_tickets_department_id ON tickets(department_id);
CREATE INDEX IF NOT EXISTS idx_tickets_created_at ON tickets(created_at);
CREATE INDEX IF NOT EXISTS idx_tickets_due_date ON tickets(due_date);
CREATE INDEX IF NOT EXISTS idx_tickets_ticket_number ON tickets(ticket_number);
CREATE INDEX IF NOT EXISTS idx_tickets_status_priority ON tickets(status, priority);
CREATE INDEX IF NOT EXISTS idx_tickets_created_by_status ON tickets(created_by, status);
CREATE INDEX IF NOT EXISTS idx_tickets_assigned_to_status ON tickets(assigned_to, status);

-- Restore composite indexes
CREATE INDEX IF NOT EXISTS idx_tickets_active_tickets ON tickets(status, priority, created_at) 
    WHERE status IN ('OPEN', 'IN_PROGRESS', 'ON_HOLD');

CREATE INDEX IF NOT EXISTS idx_tickets_user_active ON tickets(created_by, status, created_at)
    WHERE status IN ('OPEN', 'IN_PROGRESS', 'ON_HOLD');

CREATE INDEX IF NOT EXISTS idx_tickets_assignee_active ON tickets(assigned_to, status, priority)
    WHERE assigned_to IS NOT NULL AND status IN ('OPEN', 'IN_PROGRESS', 'ON_HOLD');

-- Restore trigger
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_tickets_updated_at 
    BEFORE UPDATE ON tickets 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();

-- Step 4: Log rollback completion
-- =============================================================================

INSERT INTO category_migration_log_v4 (migration_step, tickets_affected, notes)
VALUES ('ROLLBACK_COMPLETE', (SELECT COUNT(*) FROM tickets), 'Rollback of V4 migration completed successfully');

-- Step 5: Clean up migration tables (optional)
-- =============================================================================

-- Uncomment the following lines if you want to clean up migration tables after successful rollback
-- DROP TABLE IF EXISTS category_migration_mapping_v4;
-- DROP TABLE IF EXISTS subcategory_migration_mapping_v4;
-- DROP VIEW IF EXISTS migration_validation_v4;

-- Step 6: Verification queries
-- =============================================================================

-- Verify rollback was successful
SELECT 
    'Rollback Verification' as check_type,
    category,
    COUNT(*) as ticket_count
FROM tickets 
GROUP BY category
ORDER BY category;

-- Check if all original categories are restored
SELECT 
    CASE 
        WHEN COUNT(DISTINCT category) = 8 THEN 'SUCCESS: All 8 original categories restored'
        ELSE 'WARNING: Expected 8 categories, found ' || COUNT(DISTINCT category)
    END as rollback_status
FROM tickets;

-- Add comment
COMMENT ON TABLE tickets_backup_before_rollback_v4 IS 'Backup of tickets table before V4 rollback';
