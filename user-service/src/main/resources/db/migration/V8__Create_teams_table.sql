-- Migration: Create Teams and Team Members tables
-- Version: V8
-- Description: Add team management functionality to the user service
-- Author: gvkss team
-- Date: 2024

-- Create teams table
CREATE TABLE teams (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    department_id BIGINT REFERENCES departments(id) ON DELETE CASCADE,
    team_lead_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT teams_name_not_empty CHECK (LENGTH(TRIM(name)) > 0),
    CONSTRAINT teams_department_required CHECK (department_id IS NOT NULL)
);

-- Create team_members table
CREATE TABLE team_members (
    id BIGSERIAL PRIMARY KEY,
    team_id BIGINT REFERENCES teams(id) ON DELETE CASCADE,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    role VARCHAR(50) DEFAULT 'MEMBER',
    is_active BOOLEAN DEFAULT TRUE,
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT team_members_unique UNIQUE(team_id, user_id),
    CONSTRAINT team_members_role_check CHECK (role IN ('LEAD', 'MEMBER')),
    CONSTRAINT team_members_team_required CHECK (team_id IS NOT NULL),
    CONSTRAINT team_members_user_required CHECK (user_id IS NOT NULL)
);

-- Create indexes for performance
CREATE INDEX idx_teams_department_id ON teams(department_id);
CREATE INDEX idx_teams_team_lead_id ON teams(team_lead_id);
CREATE INDEX idx_teams_is_active ON teams(is_active);
CREATE INDEX idx_team_members_team_id ON team_members(team_id);
CREATE INDEX idx_team_members_user_id ON team_members(user_id);
CREATE INDEX idx_team_members_is_active ON team_members(is_active);

-- Add comments for documentation
COMMENT ON TABLE teams IS 'Teams within departments for organizing support staff';
COMMENT ON COLUMN teams.name IS 'Team name (e.g., "Level 1 Support", "Network Team")';
COMMENT ON COLUMN teams.description IS 'Optional team description';
COMMENT ON COLUMN teams.department_id IS 'Department this team belongs to';
COMMENT ON COLUMN teams.team_lead_id IS 'User who leads this team';
COMMENT ON COLUMN teams.is_active IS 'Whether the team is currently active';

COMMENT ON TABLE team_members IS 'Membership of users in teams';
COMMENT ON COLUMN team_members.team_id IS 'Team the user belongs to';
COMMENT ON COLUMN team_members.user_id IS 'User who is a member of the team';
COMMENT ON COLUMN team_members.role IS 'Role within the team (LEAD or MEMBER)';
COMMENT ON COLUMN team_members.is_active IS 'Whether the membership is currently active';
COMMENT ON COLUMN team_members.joined_at IS 'When the user joined the team';
