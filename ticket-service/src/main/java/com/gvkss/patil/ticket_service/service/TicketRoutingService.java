package com.gvkss.patil.ticket_service.service;

import com.gvkss.patil.ticket_service.enums.TicketCategory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Service for intelligent ticket routing and department assignment.
 * Maps ticket categories to appropriate departments based on business rules.
 * 
 * Industry-grade solution with:
 * - Category-based routing
 * - Fallback mechanisms
 * - Logging and monitoring
 * - Easy to configure and maintain
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TicketRoutingService {
    
    /**
     * Category to Department Code mapping
     * Maps ticket categories to department codes for automatic routing
     * Uses the defaultDepartment from TicketCategory enum as base, then maps to actual department codes
     */
    private static final Map<TicketCategory, String> CATEGORY_TO_DEPARTMENT_MAP = new HashMap<>();
    
    static {
        // Initialize category-to-department mapping based on available categories
        // Updated to new target department codes with backward-compat handling in validation
        CATEGORY_TO_DEPARTMENT_MAP.put(TicketCategory.APPLICATIONS, "APPS");
        CATEGORY_TO_DEPARTMENT_MAP.put(TicketCategory.NETWORK, "NETWORK_SUPPORT");
        CATEGORY_TO_DEPARTMENT_MAP.put(TicketCategory.INFRASTRUCTURE, "IT_INFRA");
        CATEGORY_TO_DEPARTMENT_MAP.put(TicketCategory.SECURITY, "SECURITY_SUPPORT");
        CATEGORY_TO_DEPARTMENT_MAP.put(TicketCategory.SAP, "SAP_SUPPORT");
        // New categories routing
        CATEGORY_TO_DEPARTMENT_MAP.put(TicketCategory.PARTNERS, "PARTNERS_SUPPORT");
        CATEGORY_TO_DEPARTMENT_MAP.put(TicketCategory.THIRD_PARTY_SYSTEMS, "THIRD_PARTY_SUPPORT");
    }
    
    /**
     * Get department code for a given ticket category
     * 
     * @param category The ticket category
     * @return Department code, or GENERAL_IT as fallback
     */
    public String getDepartmentCodeForCategory(TicketCategory category) {
        if (category == null) {
            log.warn("Null category provided to ticket routing service. Using GENERAL_IT as fallback");
            return "GENERAL_IT";
        }
        
        String departmentCode = CATEGORY_TO_DEPARTMENT_MAP.get(category);
        
        if (departmentCode == null) {
            log.warn("No department mapping found for category: {}. Using GENERAL_IT as fallback", category);
            departmentCode = "GENERAL_IT";
        }
        
        log.debug("Routed category {} to department code {}", category, departmentCode);
        return departmentCode;
    }
    
    /**
     * Check if a category has a department mapping
     * 
     * @param category The ticket category
     * @return true if mapping exists
     */
    public boolean hasDepartmentMapping(TicketCategory category) {
        return category != null && CATEGORY_TO_DEPARTMENT_MAP.containsKey(category);
    }
    
    /**
     * Get all category-to-department mappings
     * Useful for admin configuration UI
     * 
     * @return Map of categories to department codes
     */
    public Map<TicketCategory, String> getAllMappings() {
        return new HashMap<>(CATEGORY_TO_DEPARTMENT_MAP);
    }
    
    /**
     * Validate department assignment based on category
     * 
     * @param category The ticket category
     * @param departmentCode The assigned department code
     * @return true if assignment is valid
     */
    public boolean validateDepartmentAssignment(TicketCategory category, String departmentCode) {
        if (category == null || departmentCode == null) {
            return false;
        }
        
        String expectedDepartment = getDepartmentCodeForCategory(category);
        boolean isValid = expectedDepartment.equals(departmentCode)
                || isLegacyDepartmentCodeAllowed(category, departmentCode);
        
        if (!isValid) {
            log.warn("Department assignment mismatch: category {} expected {} but got {}", 
                    category, expectedDepartment, departmentCode);
        }
        
        return isValid;
    }

    /**
     * Normalize a provided department code to the new canonical code for a given category.
     * This provides backward compatibility for legacy codes during the rollout window.
     *
     * @param category The ticket category
     * @param providedCode The provided department code (possibly legacy)
     * @return The normalized, canonical department code
     */
    public String normalizeDepartmentCodeForCategory(TicketCategory category, String providedCode) {
        if (category == null || providedCode == null) {
            return providedCode;
        }

        switch (category) {
            case APPLICATIONS:
                // Legacy: APP_SUPPORT -> APPS
                return "APP_SUPPORT".equals(providedCode) ? "APPS" : providedCode;
            case NETWORK:
                // Legacy: IT_INFRA (previously used) -> NETWORK_SUPPORT
                return "IT_INFRA".equals(providedCode) ? "NETWORK_SUPPORT" : providedCode;
            case SECURITY:
                // Legacy: SECURITY -> SECURITY_SUPPORT
                return "SECURITY".equals(providedCode) ? "SECURITY_SUPPORT" : providedCode;
            case SAP:
                // No change: SAP_SUPPORT remains SAP_SUPPORT
                return providedCode;
            case INFRASTRUCTURE:
                // No change: IT_INFRA remains IT_INFRA
                return providedCode;
            default:
                return providedCode;
        }
    }

    /**
     * Check if a legacy department code is acceptable for the given category.
     * Accepts legacy codes during migration so existing data/clients continue to work.
     *
     * @param category The ticket category
     * @param providedCode The provided department code
     * @return true if the legacy code is allowed for this category
     */
    private boolean isLegacyDepartmentCodeAllowed(TicketCategory category, String providedCode) {
        if (providedCode == null || category == null) {
            return false;
        }

        switch (category) {
            case APPLICATIONS:
                return "APP_SUPPORT".equals(providedCode);
            case NETWORK:
                // Previously routed to IT_INFRA; accept during migration window
                return "IT_INFRA".equals(providedCode);
            case SECURITY:
                return "SECURITY".equals(providedCode);
            case SAP:
                // No legacy difference
                return false;
            case INFRASTRUCTURE:
                // No legacy difference (remains IT_INFRA)
                return false;
            default:
                return false;
        }
    }
}

