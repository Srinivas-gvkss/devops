-- =============================================================================
-- IT Support Ticketing System - Ticket Service Database Migration V2
-- Add fields inspired by ticket-mockup to tickets table
-- =============================================================================

-- Add new columns to tickets table
ALTER TABLE tickets 
ADD COLUMN IF NOT EXISTS sub_category VARCHAR(100),
ADD COLUMN IF NOT EXISTS user_name VARCHAR(200),
ADD COLUMN IF NOT EXISTS employee_id VARCHAR(50),
ADD COLUMN IF NOT EXISTS position VARCHAR(100),
ADD COLUMN IF NOT EXISTS plant_location VARCHAR(50);

-- Add indexes for the new fields for better query performance
CREATE INDEX IF NOT EXISTS idx_tickets_sub_category ON tickets(sub_category);
CREATE INDEX IF NOT EXISTS idx_tickets_employee_id ON tickets(employee_id);
CREATE INDEX IF NOT EXISTS idx_tickets_plant_location ON tickets(plant_location);
CREATE INDEX IF NOT EXISTS idx_tickets_user_name ON tickets(user_name);

-- Add composite index for filtering by plant and category
CREATE INDEX IF NOT EXISTS idx_tickets_plant_category ON tickets(plant_location, category);

-- Add composite index for user queries
CREATE INDEX IF NOT EXISTS idx_tickets_employee_status ON tickets(employee_id, status);

-- Add column comments for documentation
COMMENT ON COLUMN tickets.sub_category IS 'Specific sub-category within the main category (e.g., "Laptop Issues" under "Hardware")';
COMMENT ON COLUMN tickets.user_name IS 'Full name of the user who created the ticket (for display purposes)';
COMMENT ON COLUMN tickets.employee_id IS 'Employee ID of the user (e.g., EMP001234)';
COMMENT ON COLUMN tickets.position IS 'Position/role of the user (e.g., Plant Worker, Manager, etc.)';
COMMENT ON COLUMN tickets.plant_location IS 'Plant location identifier (e.g., plant-001, head-office)';
