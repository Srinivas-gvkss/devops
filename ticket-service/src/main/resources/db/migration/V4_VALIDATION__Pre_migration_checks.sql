-- =============================================================================
-- IT Support Ticketing System - Database Migration V4 Validation
-- Pre-migration validation checks to ensure system is ready for migration
-- =============================================================================

-- This script performs validation checks before applying V4 migration
-- All checks should pass before proceeding with the migration

-- Step 1: Check if tickets table exists and has data
-- =============================================================================

SELECT 
    'CHECK_1' as check_id,
    'Tickets Table Exists' as check_name,
    CASE 
        WHEN EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'tickets') 
        THEN 'PASS' 
        ELSE 'FAIL' 
    END as status,
    CASE 
        WHEN EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'tickets') 
        THEN 'Tickets table exists' 
        ELSE 'Tickets table does not exist' 
    END as message;

-- Step 2: Check if tickets table has data
-- =============================================================================

SELECT 
    'CHECK_2' as check_id,
    'Tickets Table Has Data' as check_name,
    CASE 
        WHEN (SELECT COUNT(*) FROM tickets) > 0 
        THEN 'PASS' 
        ELSE 'WARNING' 
    END as status,
    CASE 
        WHEN (SELECT COUNT(*) FROM tickets) > 0 
        THEN 'Tickets table has ' || (SELECT COUNT(*) FROM tickets) || ' records' 
        ELSE 'Tickets table is empty - migration will have no effect' 
    END as message;

-- Step 3: Check current categories
-- =============================================================================

SELECT 
    'CHECK_3' as check_id,
    'Current Categories Valid' as check_name,
    CASE 
        WHEN COUNT(*) = 8 THEN 'PASS'
        ELSE 'WARNING'
    END as status,
    'Found ' || COUNT(*) || ' distinct categories: ' || string_agg(category, ', ') as message
FROM (
    SELECT DISTINCT category FROM tickets
) t;

-- Step 4: Check for expected categories (current system)
-- =============================================================================

SELECT 
    'CHECK_4' as check_id,
    'Expected Categories Present' as check_name,
    CASE 
        WHEN COUNT(*) = 8 THEN 'PASS'
        ELSE 'FAIL'
    END as status,
    CASE 
        WHEN COUNT(*) = 8 THEN 'All expected categories present'
        ELSE 'Missing categories: ' || string_agg(expected, ', ') 
    END as message
FROM (
    SELECT unnest(ARRAY['IT_SUPPORT', 'HR_SUPPORT', 'FACILITIES', 'GENERAL_INQUIRY', 'SECURITY', 'SAP_SUPPORT', 'NETWORK', 'HARDWARE']) as expected
) e
WHERE e.expected NOT IN (SELECT DISTINCT category FROM tickets);

-- Step 5: Check for unexpected categories
-- =============================================================================

SELECT 
    'CHECK_5' as check_id,
    'No Unexpected Categories' as check_name,
    CASE 
        WHEN COUNT(*) = 0 THEN 'PASS'
        ELSE 'WARNING'
    END as status,
    CASE 
        WHEN COUNT(*) = 0 THEN 'No unexpected categories found'
        ELSE 'Unexpected categories found: ' || string_agg(category, ', ')
    END as message
FROM (
    SELECT DISTINCT category FROM tickets
    WHERE category NOT IN ('IT_SUPPORT', 'HR_SUPPORT', 'FACILITIES', 'GENERAL_INQUIRY', 'SECURITY', 'SAP_SUPPORT', 'NETWORK', 'HARDWARE')
) t;

-- Step 6: Check subcategories
-- =============================================================================

SELECT 
    'CHECK_6' as check_id,
    'Subcategories Present' as check_name,
    CASE 
        WHEN COUNT(*) > 0 THEN 'PASS'
        ELSE 'WARNING'
    END as status,
    'Found ' || COUNT(*) || ' distinct subcategories' as message
FROM (
    SELECT DISTINCT sub_category FROM tickets WHERE sub_category IS NOT NULL
) t;

-- Step 7: Check for NULL subcategories
-- =============================================================================

SELECT 
    'CHECK_7' as check_id,
    'NULL Subcategories Check' as check_name,
    CASE 
        WHEN COUNT(*) = 0 THEN 'PASS'
        ELSE 'WARNING'
    END as status,
    CASE 
        WHEN COUNT(*) = 0 THEN 'No NULL subcategories found'
        ELSE 'Found ' || COUNT(*) || ' tickets with NULL subcategories'
    END as message
FROM tickets 
WHERE sub_category IS NULL;

-- Step 8: Check ticket statuses
-- =============================================================================

SELECT 
    'CHECK_8' as check_id,
    'Ticket Statuses Valid' as check_name,
    CASE 
        WHEN COUNT(*) = 0 THEN 'PASS'
        ELSE 'WARNING'
    END as status,
    CASE 
        WHEN COUNT(*) = 0 THEN 'All ticket statuses are valid'
        ELSE 'Invalid statuses found: ' || string_agg(DISTINCT status, ', ')
    END as message
FROM tickets 
WHERE status NOT IN ('OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED', 'ON_HOLD', 'CANCELLED', 'REJECTED');

-- Step 9: Check ticket priorities
-- =============================================================================

SELECT 
    'CHECK_9' as check_id,
    'Ticket Priorities Valid' as check_name,
    CASE 
        WHEN COUNT(*) = 0 THEN 'PASS'
        ELSE 'WARNING'
    END as status,
    CASE 
        WHEN COUNT(*) = 0 THEN 'All ticket priorities are valid'
        ELSE 'Invalid priorities found: ' || string_agg(DISTINCT priority, ', ')
    END as message
FROM tickets 
WHERE priority NOT IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL');

-- Step 10: Check for orphaned tickets (no creator)
-- =============================================================================

SELECT 
    'CHECK_10' as check_id,
    'No Orphaned Tickets' as check_name,
    CASE 
        WHEN COUNT(*) = 0 THEN 'PASS'
        ELSE 'FAIL'
    END as status,
    CASE 
        WHEN COUNT(*) = 0 THEN 'No orphaned tickets found'
        ELSE 'Found ' || COUNT(*) || ' tickets with invalid created_by'
    END as message
FROM tickets t
LEFT JOIN users u ON t.created_by = u.id
WHERE u.id IS NULL;

-- Step 11: Check for tickets with invalid assignees
-- =============================================================================

SELECT 
    'CHECK_11' as check_id,
    'Assignee Validation' as check_name,
    CASE 
        WHEN COUNT(*) = 0 THEN 'PASS'
        ELSE 'WARNING'
    END as status,
    CASE 
        WHEN COUNT(*) = 0 THEN 'All assigned tickets have valid assignees'
        ELSE 'Found ' || COUNT(*) || ' tickets with invalid assignees'
    END as message
FROM tickets t
LEFT JOIN users u ON t.assigned_to = u.id
WHERE t.assigned_to IS NOT NULL AND u.id IS NULL;

-- Step 12: Check for tickets with invalid departments
-- =============================================================================

SELECT 
    'CHECK_12' as check_id,
    'Department Validation' as check_name,
    CASE 
        WHEN COUNT(*) = 0 THEN 'PASS'
        ELSE 'WARNING'
    END as status,
    CASE 
        WHEN COUNT(*) = 0 THEN 'All tickets have valid departments'
        ELSE 'Found ' || COUNT(*) || ' tickets with invalid departments'
    END as message
FROM tickets t
LEFT JOIN departments d ON t.department_id = d.id
WHERE t.department_id IS NOT NULL AND d.id IS NULL;

-- Step 13: Check database constraints
-- =============================================================================

SELECT 
    'CHECK_13' as check_id,
    'Database Constraints' as check_name,
    CASE 
        WHEN COUNT(*) = 0 THEN 'PASS'
        ELSE 'FAIL'
    END as status,
    CASE 
        WHEN COUNT(*) = 0 THEN 'All database constraints are valid'
        ELSE 'Constraint violations found: ' || COUNT(*) || ' records'
    END as message
FROM tickets 
WHERE ticket_number IS NULL OR title IS NULL OR description IS NULL OR category IS NULL;

-- Step 14: Check for duplicate ticket numbers
-- =============================================================================

SELECT 
    'CHECK_14' as check_id,
    'No Duplicate Ticket Numbers' as check_name,
    CASE 
        WHEN COUNT(*) = 0 THEN 'PASS'
        ELSE 'FAIL'
    END as status,
    CASE 
        WHEN COUNT(*) = 0 THEN 'No duplicate ticket numbers found'
        ELSE 'Found ' || COUNT(*) || ' duplicate ticket numbers'
    END as message
FROM (
    SELECT ticket_number, COUNT(*) as cnt
    FROM tickets 
    GROUP BY ticket_number 
    HAVING COUNT(*) > 1
) t;

-- Step 15: Check migration readiness
-- =============================================================================

SELECT 
    'CHECK_15' as check_id,
    'Migration Readiness' as check_name,
    CASE 
        WHEN (SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'tickets') > 0 
         AND (SELECT COUNT(*) FROM tickets) >= 0
         AND (SELECT COUNT(*) FROM (
             SELECT DISTINCT category FROM tickets
             WHERE category NOT IN ('IT_SUPPORT', 'HR_SUPPORT', 'FACILITIES', 'GENERAL_INQUIRY', 'SECURITY', 'SAP_SUPPORT', 'NETWORK', 'HARDWARE')
         ) t) = 0
        THEN 'PASS'
        ELSE 'FAIL'
    END as status,
    CASE 
        WHEN (SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'tickets') > 0 
         AND (SELECT COUNT(*) FROM tickets) >= 0
         AND (SELECT COUNT(*) FROM (
             SELECT DISTINCT category FROM tickets
             WHERE category NOT IN ('IT_SUPPORT', 'HR_SUPPORT', 'FACILITIES', 'GENERAL_INQUIRY', 'SECURITY', 'SAP_SUPPORT', 'NETWORK', 'HARDWARE')
         ) t) = 0
        THEN 'System is ready for V4 migration'
        ELSE 'System is not ready for V4 migration - please fix issues above'
    END as message;

-- Step 16: Summary report
-- =============================================================================

SELECT 
    '=== VALIDATION SUMMARY ===' as check_id,
    '' as check_name,
    '' as status,
    '' as message;

SELECT 
    'SUMMARY' as check_id,
    'Total Checks' as check_name,
    'INFO' as status,
    '15 validation checks performed' as message
UNION ALL
SELECT 
    'SUMMARY' as check_id,
    'Passed Checks' as check_name,
    'INFO' as status,
    (SELECT COUNT(*) FROM (
        SELECT 'CHECK_1' as check_id, CASE WHEN EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'tickets') THEN 'PASS' ELSE 'FAIL' END as status
        UNION ALL
        SELECT 'CHECK_2', CASE WHEN (SELECT COUNT(*) FROM tickets) > 0 THEN 'PASS' ELSE 'WARNING' END
        UNION ALL
        SELECT 'CHECK_3', CASE WHEN (SELECT COUNT(DISTINCT category) FROM tickets) = 8 THEN 'PASS' ELSE 'WARNING' END
        UNION ALL
        SELECT 'CHECK_4', CASE WHEN (SELECT COUNT(*) FROM (SELECT unnest(ARRAY['IT_SUPPORT', 'HR_SUPPORT', 'FACILITIES', 'GENERAL_INQUIRY', 'SECURITY', 'SAP_SUPPORT', 'NETWORK', 'HARDWARE']) as expected) e WHERE e.expected NOT IN (SELECT DISTINCT category FROM tickets)) = 8 THEN 'PASS' ELSE 'FAIL' END
        UNION ALL
        SELECT 'CHECK_5', CASE WHEN (SELECT COUNT(*) FROM (SELECT DISTINCT category FROM tickets WHERE category NOT IN ('IT_SUPPORT', 'HR_SUPPORT', 'FACILITIES', 'GENERAL_INQUIRY', 'SECURITY', 'SAP_SUPPORT', 'NETWORK', 'HARDWARE')) t) = 0 THEN 'PASS' ELSE 'WARNING' END
        UNION ALL
        SELECT 'CHECK_6', CASE WHEN (SELECT COUNT(DISTINCT sub_category) FROM tickets WHERE sub_category IS NOT NULL) > 0 THEN 'PASS' ELSE 'WARNING' END
        UNION ALL
        SELECT 'CHECK_7', CASE WHEN (SELECT COUNT(*) FROM tickets WHERE sub_category IS NULL) = 0 THEN 'PASS' ELSE 'WARNING' END
        UNION ALL
        SELECT 'CHECK_8', CASE WHEN (SELECT COUNT(*) FROM tickets WHERE status NOT IN ('OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED', 'ON_HOLD', 'CANCELLED', 'REJECTED')) = 0 THEN 'PASS' ELSE 'WARNING' END
        UNION ALL
        SELECT 'CHECK_9', CASE WHEN (SELECT COUNT(*) FROM tickets WHERE priority NOT IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')) = 0 THEN 'PASS' ELSE 'WARNING' END
        UNION ALL
        SELECT 'CHECK_10', CASE WHEN (SELECT COUNT(*) FROM tickets t LEFT JOIN users u ON t.created_by = u.id WHERE u.id IS NULL) = 0 THEN 'PASS' ELSE 'FAIL' END
        UNION ALL
        SELECT 'CHECK_11', CASE WHEN (SELECT COUNT(*) FROM tickets t LEFT JOIN users u ON t.assigned_to = u.id WHERE t.assigned_to IS NOT NULL AND u.id IS NULL) = 0 THEN 'PASS' ELSE 'WARNING' END
        UNION ALL
        SELECT 'CHECK_12', CASE WHEN (SELECT COUNT(*) FROM tickets t LEFT JOIN departments d ON t.department_id = d.id WHERE t.department_id IS NOT NULL AND d.id IS NULL) = 0 THEN 'PASS' ELSE 'WARNING' END
        UNION ALL
        SELECT 'CHECK_13', CASE WHEN (SELECT COUNT(*) FROM tickets WHERE ticket_number IS NULL OR title IS NULL OR description IS NULL OR category IS NULL) = 0 THEN 'PASS' ELSE 'FAIL' END
        UNION ALL
        SELECT 'CHECK_14', CASE WHEN (SELECT COUNT(*) FROM (SELECT ticket_number, COUNT(*) as cnt FROM tickets GROUP BY ticket_number HAVING COUNT(*) > 1) t) = 0 THEN 'PASS' ELSE 'FAIL' END
        UNION ALL
        SELECT 'CHECK_15', CASE WHEN (SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'tickets') > 0 AND (SELECT COUNT(*) FROM tickets) >= 0 AND (SELECT COUNT(*) FROM (SELECT DISTINCT category FROM tickets WHERE category NOT IN ('IT_SUPPORT', 'HR_SUPPORT', 'FACILITIES', 'GENERAL_INQUIRY', 'SECURITY', 'SAP_SUPPORT', 'NETWORK', 'HARDWARE')) t) = 0 THEN 'PASS' ELSE 'FAIL' END
    ) checks WHERE status = 'PASS'
    ) || ' checks passed' as message
UNION ALL
SELECT 
    'SUMMARY' as check_id,
    'Failed Checks' as check_name,
    'INFO' as status,
    (SELECT COUNT(*) FROM (
        SELECT 'CHECK_1' as check_id, CASE WHEN EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'tickets') THEN 'PASS' ELSE 'FAIL' END as status
        UNION ALL
        SELECT 'CHECK_2', CASE WHEN (SELECT COUNT(*) FROM tickets) > 0 THEN 'PASS' ELSE 'WARNING' END
        UNION ALL
        SELECT 'CHECK_3', CASE WHEN (SELECT COUNT(DISTINCT category) FROM tickets) = 8 THEN 'PASS' ELSE 'WARNING' END
        UNION ALL
        SELECT 'CHECK_4', CASE WHEN (SELECT COUNT(*) FROM (SELECT unnest(ARRAY['IT_SUPPORT', 'HR_SUPPORT', 'FACILITIES', 'GENERAL_INQUIRY', 'SECURITY', 'SAP_SUPPORT', 'NETWORK', 'HARDWARE']) as expected) e WHERE e.expected NOT IN (SELECT DISTINCT category FROM tickets)) = 8 THEN 'PASS' ELSE 'FAIL' END
        UNION ALL
        SELECT 'CHECK_5', CASE WHEN (SELECT COUNT(*) FROM (SELECT DISTINCT category FROM tickets WHERE category NOT IN ('IT_SUPPORT', 'HR_SUPPORT', 'FACILITIES', 'GENERAL_INQUIRY', 'SECURITY', 'SAP_SUPPORT', 'NETWORK', 'HARDWARE')) t) = 0 THEN 'PASS' ELSE 'WARNING' END
        UNION ALL
        SELECT 'CHECK_6', CASE WHEN (SELECT COUNT(DISTINCT sub_category) FROM tickets WHERE sub_category IS NOT NULL) > 0 THEN 'PASS' ELSE 'WARNING' END
        UNION ALL
        SELECT 'CHECK_7', CASE WHEN (SELECT COUNT(*) FROM tickets WHERE sub_category IS NULL) = 0 THEN 'PASS' ELSE 'WARNING' END
        UNION ALL
        SELECT 'CHECK_8', CASE WHEN (SELECT COUNT(*) FROM tickets WHERE status NOT IN ('OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED', 'ON_HOLD', 'CANCELLED', 'REJECTED')) = 0 THEN 'PASS' ELSE 'WARNING' END
        UNION ALL
        SELECT 'CHECK_9', CASE WHEN (SELECT COUNT(*) FROM tickets WHERE priority NOT IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')) = 0 THEN 'PASS' ELSE 'WARNING' END
        UNION ALL
        SELECT 'CHECK_10', CASE WHEN (SELECT COUNT(*) FROM tickets t LEFT JOIN users u ON t.created_by = u.id WHERE u.id IS NULL) = 0 THEN 'PASS' ELSE 'FAIL' END
        UNION ALL
        SELECT 'CHECK_11', CASE WHEN (SELECT COUNT(*) FROM tickets t LEFT JOIN users u ON t.assigned_to = u.id WHERE t.assigned_to IS NOT NULL AND u.id IS NULL) = 0 THEN 'PASS' ELSE 'WARNING' END
        UNION ALL
        SELECT 'CHECK_12', CASE WHEN (SELECT COUNT(*) FROM tickets t LEFT JOIN departments d ON t.department_id = d.id WHERE t.department_id IS NOT NULL AND d.id IS NULL) = 0 THEN 'PASS' ELSE 'WARNING' END
        UNION ALL
        SELECT 'CHECK_13', CASE WHEN (SELECT COUNT(*) FROM tickets WHERE ticket_number IS NULL OR title IS NULL OR description IS NULL OR category IS NULL) = 0 THEN 'PASS' ELSE 'FAIL' END
        UNION ALL
        SELECT 'CHECK_14', CASE WHEN (SELECT COUNT(*) FROM (SELECT ticket_number, COUNT(*) as cnt FROM tickets GROUP BY ticket_number HAVING COUNT(*) > 1) t) = 0 THEN 'PASS' ELSE 'FAIL' END
        UNION ALL
        SELECT 'CHECK_15', CASE WHEN (SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'tickets') > 0 AND (SELECT COUNT(*) FROM tickets) >= 0 AND (SELECT COUNT(*) FROM (SELECT DISTINCT category FROM tickets WHERE category NOT IN ('IT_SUPPORT', 'HR_SUPPORT', 'FACILITIES', 'GENERAL_INQUIRY', 'SECURITY', 'SAP_SUPPORT', 'NETWORK', 'HARDWARE')) t) = 0 THEN 'PASS' ELSE 'FAIL' END
    ) checks WHERE status = 'FAIL'
    ) || ' checks failed' as message;
