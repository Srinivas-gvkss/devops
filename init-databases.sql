-- Initialize databases for microservices
-- This script runs automatically when PostgreSQL container starts for the first time

CREATE DATABASE user_db;
CREATE DATABASE ticket_db;
CREATE DATABASE assignment_db;
CREATE DATABASE reporting_db;

-- Grant privileges (optional, but good practice)
GRANT ALL PRIVILEGES ON DATABASE user_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE ticket_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE assignment_db TO postgres;
GRANT ALL PRIVILEGES ON DATABASE reporting_db TO postgres;

