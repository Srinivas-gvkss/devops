-- V9__Insert_sample_teams.sql

-- Insert 7 sample teams into 7 departments
-- Assuming departments with these names already exist.
-- Team leads are intentionally left NULL as per request.

-- Application Support Department
INSERT INTO teams (name, description, department_id, team_lead_id, is_active, created_at, updated_at)
SELECT
    'App Support Team A',
    'Team responsible for supporting various applications.',
    d.id,
    NULL,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM departments d
WHERE d.name = 'Application Support';

-- Database Administration Department
INSERT INTO teams (name, description, department_id, team_lead_id, is_active, created_at, updated_at)
SELECT
    'DBA Team Alpha',
    'Team focused on database administration and maintenance.',
    d.id,
    NULL,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM departments d
WHERE d.name = 'Database Administration';

-- General IT Support Department
INSERT INTO teams (name, description, department_id, team_lead_id, is_active, created_at, updated_at)
SELECT
    'IT Helpdesk Team',
    'First-line support for general IT issues.',
    d.id,
    NULL,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM departments d
WHERE d.name = 'General IT Support';

-- General Support Department
INSERT INTO teams (name, description, department_id, team_lead_id, is_active, created_at, updated_at)
SELECT
    'Customer Support Team',
    'Team handling general customer inquiries and support.',
    d.id,
    NULL,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM departments d
WHERE d.name = 'General Support';

-- IT Infrastructure Department
INSERT INTO teams (name, description, department_id, team_lead_id, is_active, created_at, updated_at)
SELECT
    'Infra Operations Team',
    'Team managing IT infrastructure and network operations.',
    d.id,
    NULL,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM departments d
WHERE d.name = 'IT Infrastructure';

-- SAP Support Department
INSERT INTO teams (name, description, department_id, team_lead_id, is_active, created_at, updated_at)
SELECT
    'SAP Basis Team',
    'Specialized team for SAP system support and administration.',
    d.id,
    NULL,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM departments d
WHERE d.name = 'SAP Support';

-- Security Team Department
INSERT INTO teams (name, description, department_id, team_lead_id, is_active, created_at, updated_at)
SELECT
    'Cyber Security Team',
    'Team dedicated to maintaining system security and incident response.',
    d.id,
    NULL,
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM departments d
WHERE d.name = 'Security Team';
