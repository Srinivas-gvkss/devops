-- Reset database for clean Flyway migration
-- Run this in PostgreSQL to clean up migration conflicts

-- First, drop Flyway metadata table to start fresh
DROP TABLE IF EXISTS flyway_schema_history CASCADE;

-- Drop all application tables if they exist
DROP TABLE IF EXISTS user_roles CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS roles CASCADE;
DROP TABLE IF EXISTS departments CASCADE;
DROP TABLE IF EXISTS tickets CASCADE;
DROP TABLE IF EXISTS ticket_assignments CASCADE;
DROP TABLE IF EXISTS ticket_comments CASCADE;
DROP TABLE IF EXISTS audit_logs CASCADE;

-- Clean up any other potential tables
DROP TABLE IF EXISTS sequences CASCADE;

-- Verify clean state
\dt
