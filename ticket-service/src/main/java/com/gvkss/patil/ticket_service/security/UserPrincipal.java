package com.gvkss.patil.ticket_service.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * User Principal class for holding authenticated user information.
 * Used in security context to represent the current user.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserPrincipal {
    
    /**
     * User ID
     */
    private Long id;
    
    /**
     * User email
     */
    private String email;
    
    /**
     * User roles
     */
    private List<String> roles;
    
    /**
     * Check if user has a specific role
     * 
     * @param role The role to check
     * @return true if user has the role
     */
    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }
    
    /**
     * Check if user has any of the specified roles
     * 
     * @param roles The roles to check
     * @return true if user has any of the roles
     */
    public boolean hasAnyRole(String... roles) {
        if (this.roles == null) {
            return false;
        }
        
        for (String role : roles) {
            if (this.roles.contains(role)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Check if user is an admin
     * 
     * @return true if user is an admin
     */
    public boolean isAdmin() {
        return hasRole("SYSTEM_ADMIN");
    }
    
    /**
     * Check if user is a manager
     * 
     * @return true if user is a manager
     */
    public boolean isManager() {
        return hasAnyRole("DEPARTMENT_HEAD", "TEAM_LEAD");
    }
    
    /**
     * Check if user is a support agent
     * 
     * @return true if user is a support agent
     */
    public boolean isSupportAgent() {
        return hasRole("SUPPORT_AGENT");
    }
    
    /**
     * Check if user is an end user
     * 
     * @return true if user is an end user
     */
    public boolean isEndUser() {
        return hasRole("END_USER");
    }
}
