package com.gvkss.patil.user_service.enums;

/**
 * Enumeration representing user roles in the IT Support Ticketing System.
 * Each role has specific permissions and access levels.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
public enum UserRole {
    
    /**
     * End User - Basic user who can submit and track personal tickets
     * Access Level: 1 (Lowest)
     * Permissions: Submit tickets, view own tickets, update profile, access knowledge base
     */
    END_USER("END_USER", "End User", 1),
    
    /**
     * Support Agent - Handles assigned tickets within specialization
     * Access Level: 2
     * Permissions: Handle assigned tickets, view team queue, access knowledge base, update ticket status
     */
    SUPPORT_AGENT("SUPPORT_AGENT", "Support Agent", 2),
    
    /**
     * Team Lead - Manages team workload and performance
     * Access Level: 3
     * Permissions: Manage team workload, view team performance, assign tickets, access team reports
     */
    TEAM_LEAD("TEAM_LEAD", "Team Lead", 3),
    
    /**
     * Department Head - Departmental oversight and reporting
     * Access Level: 4
     * Permissions: Departmental oversight, view department reports, manage department users, access analytics
     */
    DEPARTMENT_HEAD("DEPARTMENT_HEAD", "Department Head", 4),
    
    /**
     * System Administrator - Full system access and management
     * Access Level: 5 (Highest)
     * Permissions: Full system access, user management, system configuration, all reports
     */
    SYSTEM_ADMIN("SYSTEM_ADMIN", "System Administrator", 5);
    
    private final String code;
    private final String displayName;
    private final int accessLevel;
    
    /**
     * Constructor for UserRole enum
     * 
     * @param code The role code
     * @param displayName The display name for the role
     * @param accessLevel The access level (1-5, where 5 is highest)
     */
    UserRole(String code, String displayName, int accessLevel) {
        this.code = code;
        this.displayName = displayName;
        this.accessLevel = accessLevel;
    }
    
    /**
     * Get the role code
     * 
     * @return The role code
     */
    public String getCode() {
        return code;
    }
    
    /**
     * Get the display name
     * 
     * @return The display name
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Get the access level
     * 
     * @return The access level (1-5)
     */
    public int getAccessLevel() {
        return accessLevel;
    }
    
    /**
     * Check if this role has higher or equal access level than the given role
     * 
     * @param otherRole The role to compare with
     * @return true if this role has higher or equal access level
     */
    public boolean hasAccessLevel(UserRole otherRole) {
        return this.accessLevel >= otherRole.accessLevel;
    }
    
    /**
     * Get role by code
     * 
     * @param code The role code
     * @return The UserRole enum value
     * @throws IllegalArgumentException if code is not found
     */
    public static UserRole fromCode(String code) {
        for (UserRole role : values()) {
            if (role.code.equals(code)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Invalid role code: " + code);
    }
    
    /**
     * Get role by display name
     * 
     * @param displayName The display name
     * @return The UserRole enum value
     * @throws IllegalArgumentException if display name is not found
     */
    public static UserRole fromDisplayName(String displayName) {
        for (UserRole role : values()) {
            if (role.displayName.equals(displayName)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Invalid role display name: " + displayName);
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}
