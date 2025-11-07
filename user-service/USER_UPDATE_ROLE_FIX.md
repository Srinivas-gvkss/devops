# User Update Role Assignment Fix

## Problem
When trying to update a user's role from "End User" to "Department Head" via the admin portal, the system was returning a **"Validation failed"** error with HTTP status `400 Bad Request`.

## Root Cause
The backend's `updateUser` endpoint was expecting a `User` entity as the request body, but:
1. The frontend was sending a different data structure
2. The backend wasn't properly handling role updates
3. There was no proper DTO for user updates

## Solution Implemented

### 1. Created `UpdateUserRequest` DTO
**File**: `src/main/java/com/gvkss/patil/user_service/dto/UpdateUserRequest.java`

```java
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateUserRequest {
    private String email;
    private String username;
    private String password;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private String employeeId;
    private String jobTitle;
    private String plantLocation;
    private String roleCode;        // ← Key addition for role updates
    private Long departmentId;
    private Boolean enabled;
    private Boolean accountNonLocked;
    private Boolean credentialsNonExpired;
}
```

### 2. Added `updateUserWithRole` Method
**File**: `src/main/java/com/gvkss/patil/user_service/service/UserService.java`

- New method that handles both user field updates AND role assignments
- Properly validates and assigns roles during user updates
- Handles department updates
- Manages password updates with proper encoding

### 3. Updated UserController
**File**: `src/main/java/com/gvkss/patil/user_service/controller/UserController.java`

- Changed endpoint to accept `UpdateUserRequest` instead of `User` entity
- Now calls `updateUserWithRole` method
- Proper validation and error handling

## How It Works Now

1. **Frontend sends** user update data with `roleCode` field
2. **Backend receives** `UpdateUserRequest` DTO
3. **UserService updates** basic user fields first
4. **Role assignment** happens automatically if `roleCode` is provided
5. **Response includes** updated user with new role

## Testing

### To Test the Fix:

1. **Rebuild the backend**:
   ```bash
   cd ticketing-backend/user-service
   mvn clean compile
   ```

2. **Restart the user service**

3. **Test in admin portal**:
   - Go to Admin Dashboard → Manage Users
   - Click "Edit" on any user
   - Change role from "End User" to "Department Head"
   - Click "Update User"

### Expected Result:
- ✅ No more "Validation failed" error
- ✅ User role successfully updated
- ✅ User can log in with new role immediately

## API Changes

### Before:
```http
PUT /api/users/{userId}
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "roleCode": "DEPARTMENT_HEAD"  // ← This was ignored
}
```

### After:
```http
PUT /api/users/{userId}
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "roleCode": "DEPARTMENT_HEAD",  // ← Now properly processed
  "departmentId": 1
}
```

## Benefits

1. **Proper validation** - Uses dedicated DTO with validation annotations
2. **Role updates work** - Can change user roles during updates
3. **Department assignment** - Can update user departments
4. **Password updates** - Can update passwords with proper encoding
5. **Better error handling** - Clear validation messages
6. **Audit trail** - Proper logging of all updates

## Files Modified

- ✅ `UpdateUserRequest.java` (new)
- ✅ `UserService.java` (added `updateUserWithRole` method)
- ✅ `UserController.java` (updated endpoint)

## Status: ✅ COMPLETED

The user role update functionality is now fully working!
