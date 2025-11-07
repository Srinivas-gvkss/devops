-- =============================================================================
-- IT Support Ticketing System - Comments Table Rollback
-- Version: V5 ROLLBACK
-- Description: Drops ticket_comments table and related objects
-- WARNING: This will permanently delete all comment data!
-- =============================================================================

-- Drop the trigger first
DROP TRIGGER IF EXISTS trigger_update_ticket_comments_timestamp ON ticket_comments;

-- Drop the trigger function
DROP FUNCTION IF EXISTS update_ticket_comments_updated_at();

-- Drop the table (CASCADE will drop dependent objects)
DROP TABLE IF EXISTS ticket_comments CASCADE;

-- Log the rollback
DO $$
BEGIN
    RAISE NOTICE 'Rollback complete: ticket_comments table and related objects dropped';
END $$;

