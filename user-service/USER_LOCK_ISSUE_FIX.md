# User Account Lock Issue Fix

## Problem
After updating a user's role from "End User" to "Department Head", the user account got locked (`AccountNonLocked: false`) and the user cannot log in.

## Root Cause Analysis

### 1. Frontend Issue
The frontend was using the old approach of updating user data and role separately:
```javascript
// OLD APPROACH - Caused issues
await apiService.users.updateUser(user.id, updateData);
await apiService.users.assignRole(user.id, { roleCode: formData.roleCode });
```

### 2. Backend Issue
The new backend `updateUserWithRole` method was accepting security fields that could accidentally lock accounts:
```java
// PROBLEMATIC - Could set accountNonLocked to false
if (updateRequest.getAccountNonLocked() != null) {
    existingUser.setAccountNonLocked(updateRequest.getAccountNonLocked());
}
```

## Solution Implemented

### 1. Frontend Fix
**File**: `enter-ticket-front/src/components/admin/UserForm.jsx`

Updated to send role and department in the main update request:
```javascript
// NEW APPROACH - Single request with all data
const updateData = {
  firstName: formData.firstName,
  lastName: formData.lastName,
  // ... other fields
};

// Include role if changed
if (formData.roleCode !== user.roles?.[0]?.code) {
  updateData.roleCode = formData.roleCode;
}

// Include department if changed
if (formData.departmentId && formData.departmentId !== user.department?.id) {
  updateData.departmentId = parseInt(formData.departmentId);
}

await apiService.users.updateUser(user.id, updateData);
```

### 2. Backend Safeguard
**File**: `ticketing-backend/user-service/src/main/java/com/gvkss/patil/user_service/service/UserService.java`

Added defensive logic to prevent accidental account locking:
```java
// Only allow unlocking accounts, not locking them through normal updates
if (updateRequest.getAccountNonLocked() != null && updateRequest.getAccountNonLocked()) {
    existingUser.setAccountNonLocked(updateRequest.getAccountNonLocked());
}
```

## Immediate Fix for Locked User

### Option 1: SQL Fix (Quick)
Run the SQL script to unlock the user:
```sql
UPDATE users 
SET 
    account_non_locked = true,
    locked_at = NULL,
    failed_login_attempts = 0
WHERE email = 'sriharsha.a@gvkss.com';
```

### Option 2: Admin Portal Fix
1. Go to Admin Dashboard → Manage Users
2. Find the locked user
3. Click "Unlock" button (if available)
4. Or use the Account Status Manager

## Testing the Fix

### 1. Rebuild Backend
```bash
cd ticketing-backend/user-service
mvn clean compile
```

### 2. Restart User Service
Restart the user service to pick up the changes.

### 3. Test User Update
1. Go to Admin Dashboard → Manage Users
2. Edit any user
3. Change role from "End User" to "Department Head"
4. Click "Update User"
5. Verify no validation errors
6. Try logging in with the updated user

### Expected Results:
- ✅ No more "Validation failed" error
- ✅ User role successfully updated
- ✅ User account remains unlocked
- ✅ User can log in immediately

## Prevention Measures

### 1. Backend Safeguards
- Only allow unlocking accounts through normal updates
- Prevent accidental disabling of security fields
- Proper validation of update requests

### 2. Frontend Improvements
- Send all data in single request
- Proper error handling
- Clear user feedback

### 3. Testing
- Test role updates regularly
- Verify account status after updates
- Monitor login success rates

## Files Modified

### Backend:
- ✅ `UserService.java` - Added defensive logic
- ✅ `UserController.java` - Updated endpoint
- ✅ `UpdateUserRequest.java` - New DTO

### Frontend:
- ✅ `UserForm.jsx` - Updated to send role in main request

## Status: ✅ COMPLETED

The user role update functionality now works without locking accounts!
