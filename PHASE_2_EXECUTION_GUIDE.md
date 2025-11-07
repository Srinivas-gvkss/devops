# 🚀 Phase 2: Database Schema Updates & Backend Changes - Execution Guide

## 📋 **Overview**
This guide provides step-by-step instructions for executing Phase 2 of the category migration process.

## ⚠️ **Prerequisites**
- Phase 1 completed successfully
- Database backup verified
- All services stopped
- Backend code updated (TicketCategory enum)

## 🔧 **Step-by-Step Execution**

### **Step 1: Verify Phase 1 Completion**
```sql
-- Connect to PostgreSQL database
psql -h localhost -U postgres -d ticket_db

-- Verify backup exists
SELECT COUNT(*) FROM tickets_backup_v4;
SELECT COUNT(*) FROM tickets;

-- Should show same count for both tables
```

### **Step 2: Apply Database Migration**
```sql
-- Apply the V4 migration
\i ticketing-backend/ticket-service/src/main/resources/db/migration/V4__Backup_and_migrate_categories.sql
```

**Expected Results:**
- Migration log entries created
- Categories updated to new values
- Subcategories updated to match mockup
- All existing tickets preserved

### **Step 3: Verify Migration Success**
```sql
-- Run post-migration validation
\i ticketing-backend/ticket-service/src/main/resources/db/migration/V4_POST_MIGRATION_VALIDATION.sql
```

**Expected Results:**
- All 13 post-migration checks should show "PASS"
- 5 categories present: INFRASTRUCTURE, APPLICATIONS, NETWORK, SECURITY, SAP
- 20 subcategories total
- No old categories remaining

### **Step 4: Verify Category Distribution**
```sql
-- Check new category distribution
SELECT 
    category,
    COUNT(*) as ticket_count,
    ROUND(COUNT(*) * 100.0 / (SELECT COUNT(*) FROM tickets), 2) as percentage
FROM tickets 
GROUP BY category
ORDER BY ticket_count DESC;
```

**Expected Results:**
- 5 categories only
- All tickets migrated successfully
- No data loss

### **Step 5: Verify Subcategory Distribution**
```sql
-- Check subcategory distribution
SELECT 
    category,
    sub_category,
    COUNT(*) as ticket_count
FROM tickets 
WHERE sub_category IS NOT NULL
GROUP BY category, sub_category
ORDER BY category, ticket_count DESC;
```

**Expected Results:**
- INFRASTRUCTURE: 5 subcategories (laptop, monitor, printer, scanner, other-hardware)
- APPLICATIONS: 4 subcategories (tms, hrms, cler-tax, other-apps)
- NETWORK: 3 subcategories (system-network, isp, connectivity)
- SECURITY: 3 subcategories (access-control, security-breach, data-security)
- SAP: 4 subcategories (mm, fico, technical, functional)

### **Step 6: Test Backend Compilation**
```bash
# Navigate to ticket-service
cd ticketing-backend/ticket-service

# Compile the service
mvn clean compile

# Check for compilation errors
mvn test-compile
```

**Expected Results:**
- No compilation errors
- All tests compile successfully
- TicketCategory enum updated correctly

### **Step 7: Verify Enum Changes**
```java
// Verify the enum has been updated correctly
// Check TicketCategory.java has 5 categories:
// - INFRASTRUCTURE
// - APPLICATIONS  
// - NETWORK
// - SECURITY
// - SAP
```

### **Step 8: Test Service Startup**
```bash
# Start the ticket service
mvn spring-boot:run

# Check logs for any errors
# Verify service starts successfully
```

**Expected Results:**
- Service starts without errors
- No category-related exceptions
- Database connections successful

## 📊 **Validation Checklist**

### **Database Validation:**
- [ ] Migration applied successfully
- [ ] 5 categories present (INFRASTRUCTURE, APPLICATIONS, NETWORK, SECURITY, SAP)
- [ ] 20 subcategories total
- [ ] No old categories remaining
- [ ] All tickets migrated
- [ ] No data loss
- [ ] Migration log entries created

### **Backend Validation:**
- [ ] TicketCategory enum updated
- [ ] TicketSubcategory enum created
- [ ] No compilation errors
- [ ] Service starts successfully
- [ ] Database connections work
- [ ] No runtime exceptions

### **Data Integrity:**
- [ ] All tickets have valid categories
- [ ] All tickets have valid subcategories
- [ ] No NULL categories or subcategories
- [ ] Ticket numbers preserved
- [ ] User assignments preserved
- [ ] Department assignments preserved

## 🚨 **Emergency Procedures**

### **If Migration Fails:**
1. Stop all operations immediately
2. Check migration log for errors
3. Review database constraints
4. Use rollback script if needed

### **If Backend Compilation Fails:**
1. Check TicketCategory enum syntax
2. Verify all method references updated
3. Check import statements
4. Review compilation errors

### **If Service Won't Start:**
1. Check database connectivity
2. Verify category enum values
3. Check application logs
4. Review configuration files

### **Emergency Rollback:**
```sql
-- Only if absolutely necessary
\i ticketing-backend/ticket-service/src/main/resources/db/migration/V4_ROLLBACK__Restore_original_categories.sql
```

## 📝 **Documentation Requirements**

### **Record the Following:**
1. **Migration execution time:** Timestamp when migration was applied
2. **Category distribution:** Results from post-migration validation
3. **Subcategory distribution:** Results from subcategory check
4. **Backend compilation:** Results from Maven compile
5. **Service startup:** Results from service startup test
6. **Any issues encountered:** Document problems and resolutions

### **Create Migration Log Entry:**
```sql
INSERT INTO category_migration_log_v4 (
    migration_step, 
    tickets_affected, 
    notes
) VALUES (
    'PHASE_2_COMPLETE',
    (SELECT COUNT(*) FROM tickets),
    'Phase 2 completed successfully - Database migrated and backend updated'
);
```

## ✅ **Phase 2 Completion Criteria**

Phase 2 is complete when:
- [ ] Database migration applied successfully
- [ ] All post-migration validation checks pass
- [ ] Backend enum updated correctly
- [ ] Service compiles without errors
- [ ] Service starts successfully
- [ ] All tickets migrated to new categories
- [ ] Subcategories match mockup exactly
- [ ] No data loss or corruption
- [ ] Migration log updated
- [ ] Documentation completed

## 🔄 **Next Steps**

After Phase 2 completion:
1. **Schedule Phase 3:** Frontend Updates
2. **Notify stakeholders:** Phase 2 complete, ready for Phase 3
3. **Prepare Phase 3:** Review frontend requirements
4. **Update project status:** Mark Phase 2 as complete

## 📞 **Support Contacts**

- **Database Administrator:** [Contact Info]
- **Backend Developer:** [Contact Info]
- **Project Manager:** [Contact Info]
- **Technical Lead:** [Contact Info]

## 📋 **Phase 2 Sign-off**

**Completed by:** _________________ **Date:** _______________
**Verified by:** _________________ **Date:** _______________
**Approved by:** _________________ **Date:** _______________

---

**Phase 2 Status:** ⏳ Ready for Execution
**Next Phase:** Phase 3 - Frontend Updates
**Estimated Duration:** 3-5 hours
**Risk Level:** Medium (Database changes and backend updates)
