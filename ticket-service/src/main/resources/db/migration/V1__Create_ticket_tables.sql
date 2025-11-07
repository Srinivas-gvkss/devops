-- =============================================================================
-- IT Support Ticketing System - Ticket Service Database Migration V1
-- Create ticket tables and indexes
-- =============================================================================

-- Create tickets table
CREATE TABLE IF NOT EXISTS tickets (
    id BIGSERIAL PRIMARY KEY,
    ticket_number VARCHAR(50) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    category VARCHAR(50) NOT NULL,
    created_by BIGINT NOT NULL,
    assigned_to BIGINT,
    department_id BIGINT,
    due_date TIMESTAMP,
    resolved_at TIMESTAMP,
    closed_at TIMESTAMP,
    resolved_by BIGINT,
    closed_by BIGINT,
    notes TEXT,
    escalation_count INTEGER NOT NULL DEFAULT 0,
    satisfaction_rating INTEGER CHECK (satisfaction_rating >= 1 AND satisfaction_rating <= 5),
    customer_feedback VARCHAR(1000),
    is_flagged BOOLEAN NOT NULL DEFAULT FALSE,
    source VARCHAR(50) DEFAULT 'WEB',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT
);

-- Create indexes for better performance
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

-- Create composite indexes for common queries
CREATE INDEX IF NOT EXISTS idx_tickets_active_tickets ON tickets(status, priority, created_at) 
    WHERE status IN ('OPEN', 'IN_PROGRESS', 'ON_HOLD');

CREATE INDEX IF NOT EXISTS idx_tickets_user_active ON tickets(created_by, status, created_at)
    WHERE status IN ('OPEN', 'IN_PROGRESS', 'ON_HOLD');

CREATE INDEX IF NOT EXISTS idx_tickets_assignee_active ON tickets(assigned_to, status, priority)
    WHERE assigned_to IS NOT NULL AND status IN ('OPEN', 'IN_PROGRESS', 'ON_HOLD');

-- Add table comments for documentation
COMMENT ON TABLE tickets IS 'Support tickets in the IT Support Ticketing System';
COMMENT ON COLUMN tickets.id IS 'Primary key - auto-generated ticket ID';
COMMENT ON COLUMN tickets.ticket_number IS 'Unique human-readable ticket number (e.g., TKT-2024-001)';
COMMENT ON COLUMN tickets.title IS 'Brief title/subject of the ticket';
COMMENT ON COLUMN tickets.description IS 'Detailed description of the issue or request';
COMMENT ON COLUMN tickets.status IS 'Current status: OPEN, IN_PROGRESS, RESOLVED, CLOSED, ON_HOLD, CANCELLED, REJECTED';
COMMENT ON COLUMN tickets.priority IS 'Priority level: LOW, MEDIUM, HIGH, CRITICAL';
COMMENT ON COLUMN tickets.category IS 'Category: INFRASTRUCTURE, APPLICATIONS, NETWORK, SECURITY, SAP';
COMMENT ON COLUMN tickets.created_by IS 'User ID who created the ticket (references user-service)';
COMMENT ON COLUMN tickets.assigned_to IS 'User ID assigned to handle the ticket (references user-service)';
COMMENT ON COLUMN tickets.department_id IS 'Department ID handling the ticket (references user-service)';
COMMENT ON COLUMN tickets.due_date IS 'Expected resolution date based on SLA';
COMMENT ON COLUMN tickets.resolved_at IS 'Timestamp when the ticket was resolved';
COMMENT ON COLUMN tickets.closed_at IS 'Timestamp when the ticket was closed';
COMMENT ON COLUMN tickets.resolved_by IS 'User ID who resolved the ticket';
COMMENT ON COLUMN tickets.closed_by IS 'User ID who closed the ticket';
COMMENT ON COLUMN tickets.notes IS 'Additional notes or internal comments';
COMMENT ON COLUMN tickets.escalation_count IS 'Number of times the ticket has been escalated';
COMMENT ON COLUMN tickets.satisfaction_rating IS 'Customer satisfaction rating (1-5)';
COMMENT ON COLUMN tickets.customer_feedback IS 'Customer feedback on resolution';
COMMENT ON COLUMN tickets.is_flagged IS 'Whether the ticket is flagged for special attention';
COMMENT ON COLUMN tickets.source IS 'Source of the ticket: WEB, EMAIL, PHONE, etc.';
COMMENT ON COLUMN tickets.created_at IS 'Timestamp when the ticket was created';
COMMENT ON COLUMN tickets.updated_at IS 'Timestamp when the ticket was last updated';
COMMENT ON COLUMN tickets.updated_by IS 'User ID who last updated the ticket';

-- Create trigger to automatically update updated_at timestamp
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

-- Create sequence for ticket numbering
CREATE SEQUENCE IF NOT EXISTS ticket_number_seq START 1;

-- Create function to generate ticket numbers
CREATE OR REPLACE FUNCTION generate_ticket_number()
RETURNS TEXT AS $$
DECLARE
    year_suffix TEXT;
    sequence_num TEXT;
BEGIN
    year_suffix := TO_CHAR(CURRENT_DATE, 'YYYY');
    sequence_num := LPAD(nextval('ticket_number_seq')::TEXT, 6, '0');
    RETURN 'TKT-' || year_suffix || '-' || sequence_num;
END;
$$ LANGUAGE plpgsql;
