# 🚀 Phase 1: Preparation & Backup - Execution Guide

## 📋 **Overview**
This guide provides step-by-step instructions for executing Phase 1 of the category migration process.

## ⚠️ **Prerequisites**
- Database access with admin privileges
- Backup storage location
- Maintenance window scheduled
- All services stopped

## 🔧 **Step-by-Step Execution**

### **Step 1: Pre-Migration Validation**
```bash
# Connect to PostgreSQL database
psql -h localhost -U postgres -d ticket_db

# Run validation checks
\i ticketing-backend/ticket-service/src/main/resources/db/migration/V4_VALIDATION__Pre_migration_checks.sql
```

**Expected Results:**
- All 15 validation checks should show "PASS" or "WARNING"
- No "FAIL" status should be present
- If any checks fail, fix the issues before proceeding

### **Step 2: Document Current State**
```sql
-- Run current state analysis
\i ticketing-backend/ticket-service/src/main/resources/db/migration/V4_DOCUMENTATION__Current_state_analysis.sql
```

**Expected Results:**
- Complete documentation of current category distribution
- Subcategory analysis
- Ticket statistics by status, priority, and department
- Summary statistics

### **Step 3: Create Backup**
```sql
-- Create backup tables
\i ticketing-backend/ticket-service/src/main/resources/db/migration/V4__Backup_and_migrate_categories.sql
```

**Expected Results:**
- `tickets_backup_v4` table created with current data
- `category_distribution_backup_v4` table created
- `category_migration_log_v4` table created
- Migration mapping tables created
- All existing tickets backed up

### **Step 4: Verify Backup**
```sql
-- Verify backup was created successfully
SELECT 
    'Backup Verification' as check_type,
    COUNT(*) as record_count,
    'tickets_backup_v4' as table_name
FROM tickets_backup_v4
UNION ALL
SELECT 
    'Original Table' as check_type,
    COUNT(*) as record_count,
    'tickets' as table_name
FROM tickets;

-- Should show same record count for both tables
```

### **Step 5: Test Migration (Dry Run)**
```sql
-- Test the migration logic without applying changes
SELECT 
    cmm.old_category,
    cmm.new_category,
    COUNT(*) as tickets_to_migrate
FROM tickets t
JOIN category_migration_mapping_v4 cmm ON t.category = cmm.old_category
GROUP BY cmm.old_category, cmm.new_category
ORDER BY cmm.old_category;
```

**Expected Results:**
- Should show migration plan for each category
- No errors in the query execution
- All existing categories should have mapping

### **Step 6: Create Rollback Plan**
```sql
-- Verify rollback script exists and is ready
\i ticketing-backend/ticket-service/src/main/resources/db/migration/V4_ROLLBACK__Restore_original_categories.sql
```

**Note:** This script is for emergency use only. Do not execute unless rollback is needed.

## 📊 **Validation Checklist**

### **Before Proceeding to Phase 2:**
- [ ] All validation checks passed
- [ ] Current state documented
- [ ] Backup tables created successfully
- [ ] Backup verification passed
- [ ] Migration mapping tables created
- [ ] Rollback script ready
- [ ] Migration log table created

### **Backup Verification:**
```sql
-- Run this query to verify backup integrity
SELECT 
    'Backup Integrity Check' as check_name,
    CASE 
        WHEN (SELECT COUNT(*) FROM tickets) = (SELECT COUNT(*) FROM tickets_backup_v4)
        THEN 'PASS - Backup matches original'
        ELSE 'FAIL - Backup count mismatch'
    END as status;
```

## 🚨 **Emergency Procedures**

### **If Backup Fails:**
1. Stop all operations immediately
2. Check database connectivity
3. Verify disk space availability
4. Check database permissions
5. Contact database administrator

### **If Validation Fails:**
1. Review failed validation checks
2. Fix data integrity issues
3. Re-run validation
4. Do not proceed until all checks pass

### **If Rollback is Needed:**
```sql
-- Emergency rollback (only if needed)
\i ticketing-backend/ticket-service/src/main/resources/db/migration/V4_ROLLBACK__Restore_original_categories.sql
```

## 📝 **Documentation Requirements**

### **Record the Following:**
1. **Pre-migration ticket count:** `SELECT COUNT(*) FROM tickets;`
2. **Category distribution:** Results from documentation script
3. **Backup creation time:** Timestamp when backup was created
4. **Validation results:** All 15 validation check results
5. **Any issues encountered:** Document any problems and resolutions

### **Create Migration Log Entry:**
```sql
INSERT INTO category_migration_log_v4 (
    migration_step, 
    tickets_affected, 
    notes
) VALUES (
    'PHASE_1_COMPLETE',
    (SELECT COUNT(*) FROM tickets),
    'Phase 1 completed successfully - Backup created and validated'
);
```

## ✅ **Phase 1 Completion Criteria**

Phase 1 is complete when:
- [ ] All validation checks pass
- [ ] Backup tables created successfully
- [ ] Current state documented
- [ ] Migration mapping tables ready
- [ ] Rollback plan verified
- [ ] Migration log updated
- [ ] Documentation completed

## 🔄 **Next Steps**

After Phase 1 completion:
1. **Schedule Phase 2:** Database Schema Updates
2. **Notify stakeholders:** Phase 1 complete, ready for Phase 2
3. **Prepare Phase 2:** Review Phase 2 requirements
4. **Update project status:** Mark Phase 1 as complete

## 📞 **Support Contacts**

- **Database Administrator:** [Contact Info]
- **Project Manager:** [Contact Info]
- **Technical Lead:** [Contact Info]
- **Emergency Contact:** [Contact Info]

## 📋 **Phase 1 Sign-off**

**Completed by:** _________________ **Date:** _______________
**Verified by:** _________________ **Date:** _______________
**Approved by:** _________________ **Date:** _______________

---

**Phase 1 Status:** ⏳ Ready for Execution
**Next Phase:** Phase 2 - Database Schema Updates
**Estimated Duration:** 2-4 hours
**Risk Level:** Low (Backup and validation only)
