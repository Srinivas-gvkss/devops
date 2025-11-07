-- V10__Add_user_status_management.sql
--
-- This migration adds user status management capabilities to the existing users table
-- Includes availability status, workload tracking, and performance metrics
--
-- IMPORTANT: This migration extends the existing users table with new columns
-- All new columns have default values to ensure backward compatibility

-- Add new columns to users table for status management
-- Note: PostgreSQL doesn't support multiple ADD COLUMN IF NOT EXISTS in one statement
-- We'll add them one by one with proper checks

DO $$
BEGIN
    -- Add availability_status column
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'availability_status'
    ) THEN
        ALTER TABLE users ADD COLUMN availability_status VARCHAR(20) DEFAULT 'AVAILABLE';
    END IF;
    
    -- Add workload_status column
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'workload_status'
    ) THEN
        ALTER TABLE users ADD COLUMN workload_status VARCHAR(20) DEFAULT 'LIGHT_LOAD';
    END IF;
    
    -- Add active_ticket_count column
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'active_ticket_count'
    ) THEN
        ALTER TABLE users ADD COLUMN active_ticket_count INTEGER DEFAULT 0;
    END IF;
    
    -- Add max_ticket_capacity column
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'max_ticket_capacity'
    ) THEN
        ALTER TABLE users ADD COLUMN max_ticket_capacity INTEGER DEFAULT 10;
    END IF;
    
    -- Add last_status_change column
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'last_status_change'
    ) THEN
        ALTER TABLE users ADD COLUMN last_status_change TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
    END IF;
    
    -- Add status_reason column
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'status_reason'
    ) THEN
        ALTER TABLE users ADD COLUMN status_reason TEXT;
    END IF;
    
    -- Add estimated_return_time column
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'estimated_return_time'
    ) THEN
        ALTER TABLE users ADD COLUMN estimated_return_time TIMESTAMP;
    END IF;
    
    -- Add working_hours column
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'working_hours'
    ) THEN
        ALTER TABLE users ADD COLUMN working_hours JSON;
    END IF;
    
    -- Add expertise column
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'expertise'
    ) THEN
        ALTER TABLE users ADD COLUMN expertise TEXT[];
    END IF;
    
    -- Add performance_score column
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'performance_score'
    ) THEN
        ALTER TABLE users ADD COLUMN performance_score DECIMAL(5,2) DEFAULT 0.00;
    END IF;
    
    -- Add can_handle_critical column
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns 
        WHERE table_name = 'users' AND column_name = 'can_handle_critical'
    ) THEN
        ALTER TABLE users ADD COLUMN can_handle_critical BOOLEAN DEFAULT false;
    END IF;
END $$;

-- Add indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_users_availability_status ON users(availability_status);
CREATE INDEX IF NOT EXISTS idx_users_workload_status ON users(workload_status);
CREATE INDEX IF NOT EXISTS idx_users_active_ticket_count ON users(active_ticket_count);
CREATE INDEX IF NOT EXISTS idx_users_last_status_change ON users(last_status_change);

-- Add check constraints for data integrity
-- Note: PostgreSQL doesn't support IF NOT EXISTS for ADD CONSTRAINT
-- We'll use DO blocks to check if constraints exist before adding them

DO $$
BEGIN
    -- Add availability status constraint
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints 
        WHERE constraint_name = 'chk_availability_status' 
        AND table_name = 'users'
    ) THEN
        ALTER TABLE users ADD CONSTRAINT chk_availability_status 
        CHECK (availability_status IN (
            'AVAILABLE', 'BUSY', 'BREAK', 'MEETING', 'TRAINING', 
            'OUT_OF_OFFICE', 'SICK_LEAVE', 'VACATION'
        ));
    END IF;
END $$;

DO $$
BEGIN
    -- Add workload status constraint
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints 
        WHERE constraint_name = 'chk_workload_status' 
        AND table_name = 'users'
    ) THEN
        ALTER TABLE users ADD CONSTRAINT chk_workload_status 
        CHECK (workload_status IN (
            'LIGHT_LOAD', 'NORMAL_LOAD', 'HEAVY_LOAD', 'OVERLOADED'
        ));
    END IF;
END $$;

DO $$
BEGIN
    -- Add active ticket count constraint
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints 
        WHERE constraint_name = 'chk_active_ticket_count' 
        AND table_name = 'users'
    ) THEN
        ALTER TABLE users ADD CONSTRAINT chk_active_ticket_count 
        CHECK (active_ticket_count >= 0);
    END IF;
END $$;

DO $$
BEGIN
    -- Add max ticket capacity constraint
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints 
        WHERE constraint_name = 'chk_max_ticket_capacity' 
        AND table_name = 'users'
    ) THEN
        ALTER TABLE users ADD CONSTRAINT chk_max_ticket_capacity 
        CHECK (max_ticket_capacity > 0);
    END IF;
END $$;

DO $$
BEGIN
    -- Add performance score constraint
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.table_constraints 
        WHERE constraint_name = 'chk_performance_score' 
        AND table_name = 'users'
    ) THEN
        ALTER TABLE users ADD CONSTRAINT chk_performance_score 
        CHECK (performance_score >= 0 AND performance_score <= 100);
    END IF;
END $$;

-- Create a function to automatically calculate workload status
CREATE OR REPLACE FUNCTION calculate_workload_status(active_count INTEGER)
RETURNS VARCHAR(20) AS $$
BEGIN
  IF active_count <= 3 THEN
    RETURN 'LIGHT_LOAD';
  ELSIF active_count <= 7 THEN
    RETURN 'NORMAL_LOAD';
  ELSIF active_count <= 12 THEN
    RETURN 'HEAVY_LOAD';
  ELSE
    RETURN 'OVERLOADED';
  END IF;
END;
$$ LANGUAGE plpgsql;

-- Create a trigger to automatically update workload status
CREATE OR REPLACE FUNCTION update_workload_status()
RETURNS TRIGGER AS $$
BEGIN
  NEW.workload_status = calculate_workload_status(NEW.active_ticket_count);
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Drop trigger if it exists and recreate
DROP TRIGGER IF EXISTS trigger_update_workload_status ON users;
CREATE TRIGGER trigger_update_workload_status
  BEFORE INSERT OR UPDATE OF active_ticket_count ON users
  FOR EACH ROW
  EXECUTE FUNCTION update_workload_status();

-- Create a view for available agents (for easier querying)
CREATE OR REPLACE VIEW available_agents AS
SELECT 
  u.id,
  u.first_name,
  u.last_name,
  u.email,
  u.availability_status,
  u.workload_status,
  u.active_ticket_count,
  u.max_ticket_capacity,
  u.expertise,
  u.performance_score,
  u.can_handle_critical,
  r.name as role_name,
  r.code as role_code,
  d.name as department_name,
  d.id as department_id
FROM users u
LEFT JOIN user_roles ur ON u.id = ur.user_id
LEFT JOIN roles r ON ur.role_id = r.id
LEFT JOIN departments d ON u.department_id = d.id
WHERE u.status = 'ACTIVE'
  AND u.enabled = true
  AND u.account_non_locked = true
  AND u.availability_status IN ('AVAILABLE', 'BUSY')
  AND u.workload_status != 'OVERLOADED';

-- Create a view for workload summary
CREATE OR REPLACE VIEW agent_workload_summary AS
SELECT 
  u.id,
  u.first_name || ' ' || u.last_name as agent_name,
  u.availability_status,
  u.workload_status,
  u.active_ticket_count,
  u.max_ticket_capacity,
  ROUND((u.active_ticket_count::DECIMAL / u.max_ticket_capacity) * 100, 2) as utilization_percentage,
  u.last_status_change,
  r.name as role_name,
  d.name as department_name
FROM users u
LEFT JOIN user_roles ur ON u.id = ur.user_id
LEFT JOIN roles r ON ur.role_id = r.id
LEFT JOIN departments d ON u.department_id = d.id
WHERE u.status = 'ACTIVE'
  AND u.enabled = true
  AND r.code IN ('SUPPORT_AGENT', 'TEAM_LEAD', 'DEPARTMENT_HEAD');

-- Update existing users with default status values
UPDATE users 
SET 
  availability_status = 'AVAILABLE',
  workload_status = 'LIGHT_LOAD',
  active_ticket_count = 0,
  max_ticket_capacity = 10,
  last_status_change = CURRENT_TIMESTAMP
WHERE availability_status IS NULL
  AND status = 'ACTIVE'
  AND enabled = true;

-- Create a table to log status changes (for audit trail)
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.tables 
        WHERE table_name = 'user_status_history'
    ) THEN
        CREATE TABLE user_status_history (
            id SERIAL PRIMARY KEY,
            user_id INTEGER NOT NULL REFERENCES users(id),
            old_status VARCHAR(20),
            new_status VARCHAR(20),
            status_type VARCHAR(20) NOT NULL, -- 'AVAILABILITY' or 'WORKLOAD'
            reason TEXT,
            changed_by INTEGER REFERENCES users(id),
            changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            ip_address INET,
            user_agent TEXT
        );
    END IF;
END $$;

-- Create indexes for status history queries
CREATE INDEX IF NOT EXISTS idx_user_status_history_user_id ON user_status_history(user_id);
CREATE INDEX IF NOT EXISTS idx_user_status_history_changed_at ON user_status_history(changed_at);
CREATE INDEX IF NOT EXISTS idx_user_status_history_status_type ON user_status_history(status_type);

-- Create a function to log status changes
CREATE OR REPLACE FUNCTION log_status_change()
RETURNS TRIGGER AS $$
BEGIN
  -- Log availability status changes
  IF OLD.availability_status IS DISTINCT FROM NEW.availability_status THEN
    INSERT INTO user_status_history (
      user_id, old_status, new_status, status_type, reason, changed_by
    ) VALUES (
      NEW.id, OLD.availability_status, NEW.availability_status, 
      'AVAILABILITY', NEW.status_reason, NEW.id
    );
  END IF;
  
  -- Log workload status changes
  IF OLD.workload_status IS DISTINCT FROM NEW.workload_status THEN
    INSERT INTO user_status_history (
      user_id, old_status, new_status, status_type, reason, changed_by
    ) VALUES (
      NEW.id, OLD.workload_status, NEW.workload_status, 
      'WORKLOAD', 'Auto-calculated', NEW.id
    );
  END IF;
  
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Create trigger to log status changes
DROP TRIGGER IF EXISTS trigger_log_status_change ON users;
CREATE TRIGGER trigger_log_status_change
  AFTER UPDATE OF availability_status, workload_status ON users
  FOR EACH ROW
  EXECUTE FUNCTION log_status_change();

-- Add comments for documentation
COMMENT ON COLUMN users.availability_status IS 'Current availability status of the user (AVAILABLE, BUSY, BREAK, etc.)';
COMMENT ON COLUMN users.workload_status IS 'Current workload status based on active ticket count (LIGHT_LOAD, NORMAL_LOAD, etc.)';
COMMENT ON COLUMN users.active_ticket_count IS 'Number of currently assigned tickets';
COMMENT ON COLUMN users.max_ticket_capacity IS 'Maximum number of tickets this user can handle simultaneously';
COMMENT ON COLUMN users.last_status_change IS 'Timestamp of last status change';
COMMENT ON COLUMN users.status_reason IS 'Reason for the last status change';
COMMENT ON COLUMN users.estimated_return_time IS 'Estimated time when user will return to available status';
COMMENT ON COLUMN users.working_hours IS 'JSON object containing working hours configuration';
COMMENT ON COLUMN users.expertise IS 'Array of categories this user has expertise in';
COMMENT ON COLUMN users.performance_score IS 'Performance score based on historical data (0-100)';
COMMENT ON COLUMN users.can_handle_critical IS 'Whether this user can handle critical priority tickets';

COMMENT ON TABLE user_status_history IS 'Audit trail for all user status changes';
COMMENT ON VIEW available_agents IS 'View of all agents currently available for ticket assignment';
COMMENT ON VIEW agent_workload_summary IS 'Summary view of all agent workloads and utilization';

-- Migration completed successfully!
-- 
-- This migration adds the following features:
-- 1. User availability status tracking
-- 2. Workload management with automatic status calculation
-- 3. Performance metrics and expertise tracking
-- 4. Audit trail for all status changes
-- 5. Optimized views for agent queries
-- 6. Automatic triggers for data consistency
--
-- Next steps:
-- 1. Update the User entity in Java to include the new fields
-- 2. Update the UserService to handle status management operations
-- 3. Update the UserController to expose status management endpoints
-- 4. Test the new functionality thoroughly
-- 5. Update the frontend to use the new status management features
