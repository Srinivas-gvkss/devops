-- =============================================================================
-- IT Support Ticketing System - Database Migration V4 Documentation
-- Current state analysis and documentation before migration
-- =============================================================================

-- This script documents the current state of the system before migration
-- Run this before applying V4 migration to understand the current data

-- Step 1: Document current category distribution
-- =============================================================================

SELECT 
    '=== CURRENT CATEGORY DISTRIBUTION ===' as section,
    '' as category,
    '' as subcategory,
    0 as count,
    0.0 as percentage;

SELECT 
    'CATEGORY' as section,
    category,
    '' as subcategory,
    COUNT(*) as count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets), 2) as percentage
FROM tickets 
GROUP BY category
ORDER BY count DESC;

-- Step 2: Document current subcategory distribution
-- =============================================================================

SELECT 
    '=== CURRENT SUBCATEGORY DISTRIBUTION ===' as section,
    '' as category,
    '' as subcategory,
    0 as count,
    0.0 as percentage;

SELECT 
    'SUBCATEGORY' as section,
    category,
    COALESCE(sub_category, 'NULL') as subcategory,
    COUNT(*) as count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets), 2) as percentage
FROM tickets 
GROUP BY category, sub_category
ORDER BY category, count DESC;

-- Step 3: Document tickets by status and category
-- =============================================================================

SELECT 
    '=== TICKETS BY STATUS AND CATEGORY ===' as section,
    '' as category,
    '' as subcategory,
    0 as count,
    0.0 as percentage;

SELECT 
    'STATUS_CATEGORY' as section,
    status || ' - ' || category as category,
    '' as subcategory,
    COUNT(*) as count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets), 2) as percentage
FROM tickets 
GROUP BY status, category
ORDER BY status, count DESC;

-- Step 4: Document tickets by priority and category
-- =============================================================================

SELECT 
    '=== TICKETS BY PRIORITY AND CATEGORY ===' as section,
    '' as category,
    '' as subcategory,
    0 as count,
    0.0 as percentage;

SELECT 
    'PRIORITY_CATEGORY' as section,
    priority || ' - ' || category as category,
    '' as subcategory,
    COUNT(*) as count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets), 2) as percentage
FROM tickets 
GROUP BY priority, category
ORDER BY priority, count DESC;

-- Step 5: Document recent tickets (last 30 days)
-- =============================================================================

SELECT 
    '=== RECENT TICKETS (LAST 30 DAYS) ===' as section,
    '' as category,
    '' as subcategory,
    0 as count,
    0.0 as percentage;

SELECT 
    'RECENT' as section,
    category,
    COALESCE(sub_category, 'NULL') as subcategory,
    COUNT(*) as count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets WHERE created_at >= CURRENT_DATE - INTERVAL '30 days'), 2) as percentage
FROM tickets 
WHERE created_at >= CURRENT_DATE - INTERVAL '30 days'
GROUP BY category, sub_category
ORDER BY count DESC;

-- Step 6: Document tickets by department
-- =============================================================================

SELECT 
    '=== TICKETS BY DEPARTMENT ===' as section,
    '' as category,
    '' as subcategory,
    0 as count,
    0.0 as percentage;

SELECT 
    'DEPARTMENT' as section,
    COALESCE(d.name, 'NULL') as category,
    '' as subcategory,
    COUNT(*) as count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets), 2) as percentage
FROM tickets t
LEFT JOIN departments d ON t.department_id = d.id
GROUP BY d.name
ORDER BY count DESC;

-- Step 7: Document tickets by creator
-- =============================================================================

SELECT 
    '=== TICKETS BY CREATOR ===' as section,
    '' as category,
    '' as subcategory,
    0 as count,
    0.0 as percentage;

SELECT 
    'CREATOR' as section,
    COALESCE(u.first_name || ' ' || u.last_name, 'User ID: ' || t.created_by) as category,
    '' as subcategory,
    COUNT(*) as count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets), 2) as percentage
FROM tickets t
LEFT JOIN users u ON t.created_by = u.id
GROUP BY t.created_by, u.first_name, u.last_name
ORDER BY count DESC
LIMIT 10;

-- Step 8: Document tickets by assignee
-- =============================================================================

SELECT 
    '=== TICKETS BY ASSIGNEE ===' as section,
    '' as category,
    '' as subcategory,
    0 as count,
    0.0 as percentage;

SELECT 
    'ASSIGNEE' as section,
    COALESCE(u.first_name || ' ' || u.last_name, 'User ID: ' || t.assigned_to) as category,
    '' as subcategory,
    COUNT(*) as count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets WHERE assigned_to IS NOT NULL), 2) as percentage
FROM tickets t
LEFT JOIN users u ON t.assigned_to = u.id
WHERE t.assigned_to IS NOT NULL
GROUP BY t.assigned_to, u.first_name, u.last_name
ORDER BY count DESC
LIMIT 10;

-- Step 9: Document tickets by creation date (monthly)
-- =============================================================================

SELECT 
    '=== TICKETS BY CREATION MONTH ===' as section,
    '' as category,
    '' as subcategory,
    0 as count,
    0.0 as percentage;

SELECT 
    'MONTHLY' as section,
    TO_CHAR(created_at, 'YYYY-MM') as category,
    '' as subcategory,
    COUNT(*) as count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets), 2) as percentage
FROM tickets 
GROUP BY TO_CHAR(created_at, 'YYYY-MM')
ORDER BY category DESC;

-- Step 10: Document tickets by resolution time
-- =============================================================================

SELECT 
    '=== TICKETS BY RESOLUTION TIME ===' as section,
    '' as category,
    '' as subcategory,
    0 as count,
    0.0 as percentage;

SELECT 
    'RESOLUTION_TIME' as section,
    CASE 
        WHEN resolved_at IS NULL THEN 'Not Resolved'
        WHEN resolved_at - created_at < INTERVAL '1 day' THEN '< 1 Day'
        WHEN resolved_at - created_at < INTERVAL '3 days' THEN '1-3 Days'
        WHEN resolved_at - created_at < INTERVAL '7 days' THEN '3-7 Days'
        WHEN resolved_at - created_at < INTERVAL '30 days' THEN '1-4 Weeks'
        ELSE '> 1 Month'
    END as category,
    '' as subcategory,
    COUNT(*) as count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets), 2) as percentage
FROM tickets 
GROUP BY 
    CASE 
        WHEN resolved_at IS NULL THEN 'Not Resolved'
        WHEN resolved_at - created_at < INTERVAL '1 day' THEN '< 1 Day'
        WHEN resolved_at - created_at < INTERVAL '3 days' THEN '1-3 Days'
        WHEN resolved_at - created_at < INTERVAL '7 days' THEN '3-7 Days'
        WHEN resolved_at - created_at < INTERVAL '30 days' THEN '1-4 Weeks'
        ELSE '> 1 Month'
    END
ORDER BY count DESC;

-- Step 11: Summary statistics
-- =============================================================================

SELECT 
    '=== SUMMARY STATISTICS ===' as section,
    '' as category,
    '' as subcategory,
    0 as count,
    0.0 as percentage;

SELECT 
    'SUMMARY' as section,
    'Total Tickets' as category,
    '' as subcategory,
    COUNT(*) as count,
    100.0 as percentage
FROM tickets
UNION ALL
SELECT 
    'SUMMARY' as section,
    'Open Tickets' as category,
    '' as subcategory,
    COUNT(*) as count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets), 2) as percentage
FROM tickets 
WHERE status IN ('OPEN', 'IN_PROGRESS', 'ON_HOLD')
UNION ALL
SELECT 
    'SUMMARY' as section,
    'Resolved Tickets' as category,
    '' as subcategory,
    COUNT(*) as count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets), 2) as percentage
FROM tickets 
WHERE status IN ('RESOLVED', 'CLOSED')
UNION ALL
SELECT 
    'SUMMARY' as section,
    'Categories' as category,
    '' as subcategory,
    COUNT(DISTINCT category) as count,
    0.0 as percentage
FROM tickets
UNION ALL
SELECT 
    'SUMMARY' as section,
    'Subcategories' as category,
    '' as subcategory,
    COUNT(DISTINCT sub_category) as count,
    0.0 as percentage
FROM tickets
WHERE sub_category IS NOT NULL;

-- Step 12: Create documentation table
-- =============================================================================

CREATE TABLE IF NOT EXISTS pre_migration_documentation_v4 (
    id BIGSERIAL PRIMARY KEY,
    documentation_type VARCHAR(50) NOT NULL,
    category VARCHAR(100),
    subcategory VARCHAR(100),
    count INTEGER,
    percentage DECIMAL(5,2),
    documented_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert summary data into documentation table
INSERT INTO pre_migration_documentation_v4 (documentation_type, category, count, percentage)
SELECT 'TOTAL_TICKETS', 'All Categories', COUNT(*), 100.0 FROM tickets
UNION ALL
SELECT 'CATEGORIES', category, COUNT(*), ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets), 2) FROM tickets GROUP BY category
UNION ALL
SELECT 'STATUS', status, COUNT(*), ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets), 2) FROM tickets GROUP BY status
UNION ALL
SELECT 'PRIORITY', priority, COUNT(*), ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets), 2) FROM tickets GROUP BY priority;

-- Add comment
COMMENT ON TABLE pre_migration_documentation_v4 IS 'Documentation of system state before V4 category migration';
