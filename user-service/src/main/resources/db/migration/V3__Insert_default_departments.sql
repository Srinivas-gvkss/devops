-- =============================================================================
-- IT Support Ticketing System - Database Migration V3
-- Insert default departments
-- =============================================================================

-- Insert default departments if they don't exist
INSERT INTO departments (name, code, description, department_type, is_active, contact_email, contact_phone, location, created_at, updated_at)
VALUES 
    ('IT Infrastructure', 'IT_INFRA', 'Hardware, network, and basic troubleshooting support', 'IT_INFRASTRUCTURE', TRUE, 'it-infra@company.com', '+1-555-0101', 'Building A, Floor 2', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Application Support', 'APP_SUPPORT', 'Business applications and software issues support', 'APPLICATION_SUPPORT', TRUE, 'app-support@company.com', '+1-555-0102', 'Building A, Floor 3', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('Security Team', 'SECURITY', 'Access control, security incidents, and compliance', 'SECURITY', TRUE, 'security@company.com', '+1-555-0103', 'Building B, Floor 1', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('SAP Support', 'SAP_SUPPORT', 'SAP functional and technical support for all modules', 'SAP_SUPPORT', TRUE, 'sap-support@company.com', '+1-555-0104', 'Building B, Floor 2', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('General IT Support', 'GENERAL_IT', 'General IT support and miscellaneous issues', 'GENERAL_IT', TRUE, 'support@company.com', '+1-555-0100', 'Building A, Floor 1', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (code) DO NOTHING;

-- Add comment
COMMENT ON TABLE departments IS 'Default organizational departments for ticket routing and management';
