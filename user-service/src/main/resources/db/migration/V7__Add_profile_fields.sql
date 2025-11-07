-- Add profile fields to users table
ALTER TABLE users ADD COLUMN IF NOT EXISTS employee_id VARCHAR(50);
ALTER TABLE users ADD COLUMN IF NOT EXISTS job_title VARCHAR(100);
ALTER TABLE users ADD COLUMN IF NOT EXISTS plant_location VARCHAR(100);

-- Add indexes for better performance
CREATE INDEX IF NOT EXISTS idx_users_employee_id ON users(employee_id);
CREATE INDEX IF NOT EXISTS idx_users_job_title ON users(job_title);
CREATE INDEX IF NOT EXISTS idx_users_plant_location ON users(plant_location);

-- Add comments for documentation
COMMENT ON COLUMN users.employee_id IS 'Employee ID for identification';
COMMENT ON COLUMN users.job_title IS 'Job title/position of the user';
COMMENT ON COLUMN users.plant_location IS 'Plant/location where user works';
