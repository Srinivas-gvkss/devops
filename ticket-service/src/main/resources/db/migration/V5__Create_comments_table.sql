-- =============================================================================
-- IT Support Ticketing System - Comments Table Migration
-- Version: V5
-- Description: Creates ticket_comments table for storing comments and internal notes
-- =============================================================================

-- Create ticket_comments table
CREATE TABLE IF NOT EXISTS ticket_comments (
    id BIGSERIAL PRIMARY KEY,
    ticket_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    user_name VARCHAR(200),
    user_email VARCHAR(255),
    comment_text TEXT NOT NULL,
    is_internal BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    
    -- Foreign key constraint
    CONSTRAINT fk_comment_ticket 
        FOREIGN KEY (ticket_id) 
        REFERENCES tickets(id) 
        ON DELETE CASCADE
);

-- Create indexes for performance optimization
CREATE INDEX idx_comments_ticket_id ON ticket_comments(ticket_id);
CREATE INDEX idx_comments_user_id ON ticket_comments(user_id);
CREATE INDEX idx_comments_created_at ON ticket_comments(created_at DESC);
CREATE INDEX idx_comments_deleted_at ON ticket_comments(deleted_at) WHERE deleted_at IS NULL;
CREATE INDEX idx_comments_ticket_user ON ticket_comments(ticket_id, user_id);
CREATE INDEX idx_comments_is_internal ON ticket_comments(is_internal) WHERE is_internal = TRUE;

-- Add table and column comments
COMMENT ON TABLE ticket_comments IS 'Stores comments and internal notes for support tickets';
COMMENT ON COLUMN ticket_comments.id IS 'Unique identifier for the comment';
COMMENT ON COLUMN ticket_comments.ticket_id IS 'Foreign key reference to tickets table';
COMMENT ON COLUMN ticket_comments.user_id IS 'ID of the user who created the comment';
COMMENT ON COLUMN ticket_comments.user_name IS 'Denormalized user name for performance';
COMMENT ON COLUMN ticket_comments.user_email IS 'Denormalized user email for performance';
COMMENT ON COLUMN ticket_comments.comment_text IS 'The actual comment content';
COMMENT ON COLUMN ticket_comments.is_internal IS 'TRUE for internal notes (staff only), FALSE for public comments';
COMMENT ON COLUMN ticket_comments.deleted_at IS 'Soft delete timestamp - NULL if not deleted';

-- Create trigger function for auto-updating updated_at timestamp
CREATE OR REPLACE FUNCTION update_ticket_comments_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Create trigger to automatically update updated_at on row updates
CREATE TRIGGER trigger_update_ticket_comments_timestamp
    BEFORE UPDATE ON ticket_comments
    FOR EACH ROW
    EXECUTE FUNCTION update_ticket_comments_updated_at();

-- Add comment to explain the trigger
COMMENT ON TRIGGER trigger_update_ticket_comments_timestamp ON ticket_comments 
    IS 'Automatically updates the updated_at timestamp when a comment is modified';

