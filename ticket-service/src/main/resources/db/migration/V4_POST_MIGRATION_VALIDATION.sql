-- =============================================================================
-- IT Support Ticketing System - Database Migration V4 Post-Migration Validation
-- Validation checks after applying V4 migration to ensure system is working correctly
-- =============================================================================

-- This script performs validation checks after applying V4 migration
-- All checks should pass after successful migration

-- Step 1: Check if migration was applied successfully
-- =============================================================================

SELECT 
    'POST_CHECK_1' as check_id,
    'Migration Applied Successfully' as check_name,
    CASE 
        WHEN EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'tickets_backup_v4') 
        THEN 'PASS' 
        ELSE 'FAIL' 
    END as status,
    CASE 
        WHEN EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'tickets_backup_v4') 
        THEN 'Migration backup tables exist' 
        ELSE 'Migration backup tables missing' 
    END as message;

-- Step 2: Check new category distribution
-- =============================================================================

SELECT 
    'POST_CHECK_2' as check_id,
    'New Categories Present' as check_name,
    CASE 
        WHEN COUNT(*) = 5 THEN 'PASS'
        ELSE 'FAIL'
    END as status,
    'Found ' || COUNT(*) || ' distinct categories: ' || string_agg(category, ', ') as message
FROM (
    SELECT DISTINCT category FROM tickets
) t;

-- Step 3: Check for expected new categories
-- =============================================================================

SELECT 
    'POST_CHECK_3' as check_id,
    'Expected New Categories Present' as check_name,
    CASE 
        WHEN COUNT(*) = 5 THEN 'PASS'
        ELSE 'FAIL'
    END as status,
    CASE 
        WHEN COUNT(*) = 5 THEN 'All expected new categories present'
        ELSE 'Missing categories: ' || string_agg(expected, ', ') 
    END as message
FROM (
    SELECT unnest(ARRAY['INFRASTRUCTURE', 'APPLICATIONS', 'NETWORK', 'SECURITY', 'SAP']) as expected
) e
WHERE e.expected NOT IN (SELECT DISTINCT category FROM tickets);

-- Step 4: Check for old categories (should be none)
-- =============================================================================

SELECT 
    'POST_CHECK_4' as check_id,
    'No Old Categories Present' as check_name,
    CASE 
        WHEN COUNT(*) = 0 THEN 'PASS'
        ELSE 'FAIL'
    END as status,
    CASE 
        WHEN COUNT(*) = 0 THEN 'No old categories found'
        ELSE 'Old categories still present: ' || string_agg(category, ', ')
    END as message
FROM (
    SELECT DISTINCT category FROM tickets
    WHERE category IN ('IT_SUPPORT', 'HR_SUPPORT', 'FACILITIES', 'GENERAL_INQUIRY', 'SAP_SUPPORT', 'HARDWARE')
) t;

-- Step 5: Check subcategory distribution
-- =============================================================================

SELECT 
    'POST_CHECK_5' as check_id,
    'Subcategories Present' as check_name,
    CASE 
        WHEN COUNT(*) > 0 THEN 'PASS'
        ELSE 'WARNING'
    END as status,
    'Found ' || COUNT(*) || ' distinct subcategories' as message
FROM (
    SELECT DISTINCT sub_category FROM tickets WHERE sub_category IS NOT NULL
) t;

-- Step 6: Check expected subcategories for each category
-- =============================================================================

-- INFRASTRUCTURE subcategories
SELECT 
    'POST_CHECK_6A' as check_id,
    'INFRASTRUCTURE Subcategories' as check_name,
    CASE 
        WHEN COUNT(*) = 5 THEN 'PASS'
        ELSE 'WARNING'
    END as status,
    'Found ' || COUNT(*) || ' INFRASTRUCTURE subcategories: ' || string_agg(sub_category, ', ') as message
FROM (
    SELECT DISTINCT sub_category FROM tickets 
    WHERE category = 'INFRASTRUCTURE' AND sub_category IS NOT NULL
) t;

-- APPLICATIONS subcategories
SELECT 
    'POST_CHECK_6B' as check_id,
    'APPLICATIONS Subcategories' as check_name,
    CASE 
        WHEN COUNT(*) = 4 THEN 'PASS'
        ELSE 'WARNING'
    END as status,
    'Found ' || COUNT(*) || ' APPLICATIONS subcategories: ' || string_agg(sub_category, ', ') as message
FROM (
    SELECT DISTINCT sub_category FROM tickets 
    WHERE category = 'APPLICATIONS' AND sub_category IS NOT NULL
) t;

-- NETWORK subcategories
SELECT 
    'POST_CHECK_6C' as check_id,
    'NETWORK Subcategories' as check_name,
    CASE 
        WHEN COUNT(*) = 3 THEN 'PASS'
        ELSE 'WARNING'
    END as status,
    'Found ' || COUNT(*) || ' NETWORK subcategories: ' || string_agg(sub_category, ', ') as message
FROM (
    SELECT DISTINCT sub_category FROM tickets 
    WHERE category = 'NETWORK' AND sub_category IS NOT NULL
) t;

-- SECURITY subcategories
SELECT 
    'POST_CHECK_6D' as check_id,
    'SECURITY Subcategories' as check_name,
    CASE 
        WHEN COUNT(*) = 3 THEN 'PASS'
        ELSE 'WARNING'
    END as status,
    'Found ' || COUNT(*) || ' SECURITY subcategories: ' || string_agg(sub_category, ', ') as message
FROM (
    SELECT DISTINCT sub_category FROM tickets 
    WHERE category = 'SECURITY' AND sub_category IS NOT NULL
) t;

-- SAP subcategories
SELECT 
    'POST_CHECK_6E' as check_id,
    'SAP Subcategories' as check_name,
    CASE 
        WHEN COUNT(*) = 4 THEN 'PASS'
        ELSE 'WARNING'
    END as status,
    'Found ' || COUNT(*) || ' SAP subcategories: ' || string_agg(sub_category, ', ') as message
FROM (
    SELECT DISTINCT sub_category FROM tickets 
    WHERE category = 'SAP' AND sub_category IS NOT NULL
) t;

-- Step 7: Check for NULL subcategories
-- =============================================================================

SELECT 
    'POST_CHECK_7' as check_id,
    'No NULL Subcategories' as check_name,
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

-- Step 8: Check ticket data integrity
-- =============================================================================

SELECT 
    'POST_CHECK_8' as check_id,
    'Ticket Data Integrity' as check_name,
    CASE 
        WHEN COUNT(*) = 0 THEN 'PASS'
        ELSE 'FAIL'
    END as status,
    CASE 
        WHEN COUNT(*) = 0 THEN 'All tickets have valid data'
        ELSE 'Found ' || COUNT(*) || ' tickets with invalid data'
    END as message
FROM tickets 
WHERE ticket_number IS NULL OR title IS NULL OR description IS NULL OR category IS NULL;

-- Step 9: Check migration log
-- =============================================================================

SELECT 
    'POST_CHECK_9' as check_id,
    'Migration Log Present' as check_name,
    CASE 
        WHEN COUNT(*) > 0 THEN 'PASS'
        ELSE 'WARNING'
    END as status,
    'Found ' || COUNT(*) || ' migration log entries' as message
FROM category_migration_log_v4;

-- Step 10: Check backup integrity
-- =============================================================================

SELECT 
    'POST_CHECK_10' as check_id,
    'Backup Integrity' as check_name,
    CASE 
        WHEN (SELECT COUNT(*) FROM tickets_backup_v4) > 0 THEN 'PASS'
        ELSE 'FAIL'
    END as status,
    'Backup contains ' || (SELECT COUNT(*) FROM tickets_backup_v4) || ' records' as message;

-- Step 11: Check category distribution percentages
-- =============================================================================

SELECT 
    'POST_CHECK_11' as check_id,
    'Category Distribution' as check_name,
    'INFO' as status,
    category || ': ' || COUNT(*) || ' tickets (' || ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets), 2) || '%)' as message
FROM tickets 
GROUP BY category
ORDER BY COUNT(*) DESC;

-- Step 12: Check subcategory distribution
-- =============================================================================

SELECT 
    'POST_CHECK_12' as check_id,
    'Subcategory Distribution' as check_name,
    'INFO' as status,
    category || ' - ' || sub_category || ': ' || COUNT(*) || ' tickets' as message
FROM tickets 
WHERE sub_category IS NOT NULL
GROUP BY category, sub_category
ORDER BY category, COUNT(*) DESC;

-- Step 13: Final migration status
-- =============================================================================

SELECT 
    'POST_CHECK_13' as check_id,
    'Migration Status' as check_name,
    CASE 
        WHEN (SELECT COUNT(DISTINCT category) FROM tickets) = 5 
         AND (SELECT COUNT(*) FROM tickets WHERE category IN ('IT_SUPPORT', 'HR_SUPPORT', 'FACILITIES', 'GENERAL_INQUIRY', 'SAP_SUPPORT', 'HARDWARE')) = 0
         AND (SELECT COUNT(*) FROM tickets WHERE ticket_number IS NULL OR title IS NULL OR description IS NULL OR category IS NULL) = 0
        THEN 'PASS'
        ELSE 'FAIL'
    END as status,
    CASE 
        WHEN (SELECT COUNT(DISTINCT category) FROM tickets) = 5 
         AND (SELECT COUNT(*) FROM tickets WHERE category IN ('IT_SUPPORT', 'HR_SUPPORT', 'FACILITIES', 'GENERAL_INQUIRY', 'SAP_SUPPORT', 'HARDWARE')) = 0
         AND (SELECT COUNT(*) FROM tickets WHERE ticket_number IS NULL OR title IS NULL OR description IS NULL OR category IS NULL) = 0
        THEN 'V4 Migration completed successfully - System ready for Phase 3'
        ELSE 'V4 Migration has issues - Please review failed checks above'
    END as message;

-- Step 14: Summary report
-- =============================================================================

SELECT 
    '=== POST-MIGRATION SUMMARY ===' as check_id,
    '' as check_name,
    '' as status,
    '' as message;

SELECT 
    'SUMMARY' as check_id,
    'Total Tickets' as check_name,
    'INFO' as status,
    (SELECT COUNT(*) FROM tickets) || ' tickets migrated successfully' as message
UNION ALL
SELECT 
    'SUMMARY' as check_id,
    'Categories' as check_name,
    'INFO' as status,
    (SELECT COUNT(DISTINCT category) FROM tickets) || ' categories (expected: 5)' as message
UNION ALL
SELECT 
    'SUMMARY' as check_id,
    'Subcategories' as check_name,
    'INFO' as status,
    (SELECT COUNT(DISTINCT sub_category) FROM tickets WHERE sub_category IS NOT NULL) || ' subcategories' as message
UNION ALL
SELECT 
    'SUMMARY' as check_id,
    'Migration Status' as check_name,
    'INFO' as status,
    CASE 
        WHEN (SELECT COUNT(DISTINCT category) FROM tickets) = 5 THEN 'SUCCESS'
        ELSE 'NEEDS_REVIEW'
    END as message;
