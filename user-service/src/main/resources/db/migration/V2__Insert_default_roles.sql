-- =============================================================================
-- IT Support Ticketing System - Database Migration V2
-- Insert default roles
-- =============================================================================

-- Insert default roles if they don't exist
INSERT INTO roles (name, code, description, role_type, access_level, is_active, is_system_defined, permissions, created_at, updated_at)
VALUES 
    ('End User', 'END_USER', 'Basic user who can submit and track personal tickets', 'END_USER', 1, TRUE, TRUE, '["SUBMIT_TICKETS", "VIEW_OWN_TICKETS", "UPDATE_PROFILE", "ACCESS_KNOWLEDGE_BASE"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Support Agent', 'SUPPORT_AGENT', 'Handles assigned tickets within specialization', 'SUPPORT_AGENT', 2, TRUE, TRUE, '["HANDLE_ASSIGNED_TICKETS", "VIEW_TEAM_QUEUE", "ACCESS_KNOWLEDGE_BASE", "UPDATE_TICKET_STATUS"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Team Lead', 'TEAM_LEAD', 'Manages team workload and performance', 'TEAM_LEAD', 3, TRUE, TRUE, '["MANAGE_TEAM_WORKLOAD", "VIEW_TEAM_PERFORMANCE", "ASSIGN_TICKETS", "ACCESS_TEAM_REPORTS"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Department Head', 'DEPARTMENT_HEAD', 'Departmental oversight and reporting', 'DEPARTMENT_HEAD', 4, TRUE, TRUE, '["DEPARTMENTAL_OVERSIGHT", "VIEW_DEPARTMENT_REPORTS", "MANAGE_DEPARTMENT_USERS", "ACCESS_ANALYTICS"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('System Administrator', 'SYSTEM_ADMIN', 'Full system access and management', 'SYSTEM_ADMIN', 5, TRUE, TRUE, '["FULL_SYSTEM_ACCESS", "USER_MANAGEMENT", "SYSTEM_CONFIGURATION", "ALL_REPORTS"]', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (code) DO NOTHING;

-- Add comment
COMMENT ON TABLE roles IS 'Default system roles with predefined permissions';
