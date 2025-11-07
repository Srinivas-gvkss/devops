package com.gvkss.patil.user_service.enums;

/**
 * Enumeration representing department types in the IT Support Ticketing System.
 * Each department type has specific responsibilities and support areas.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
public enum DepartmentType {
    
    /**
     * IT Infrastructure Team
     * Responsibilities: Hardware, network, basic troubleshooting
     * Coverage: Desktop support, printer issues, basic connectivity
     * SLA: 90% resolution within 4 hours
     */
    IT_INFRASTRUCTURE("IT_INFRASTRUCTURE", "IT Infrastructure", "Hardware, network, basic troubleshooting"),
    
    /**
     * Application Support Team
     * Responsibilities: Business applications, software issues
     * Coverage: CRM, ERP, custom applications
     * SLA: 85% resolution within 1 business day
     */
    APPLICATION_SUPPORT("APPLICATION_SUPPORT", "Application Support", "Business applications, software issues"),
    
    /**
     * Security Team
     * Responsibilities: Access control, security incidents
     * Coverage: Account management, security breaches, compliance
     * SLA: 95% response within 1 hour for critical security issues
     */
    SECURITY("SECURITY", "Security", "Access control, security incidents"),
    
    /**
     * SAP Support Team
     * Responsibilities: SAP functional and technical support
     * Coverage: All SAP modules, integrations, custom development
     * SLA: 90% resolution within 6 hours for business-critical issues
     */
    SAP_SUPPORT("SAP_SUPPORT", "SAP Support", "SAP functional and technical support"),
    
    /**
     * Network Team
     * Responsibilities: Network infrastructure, connectivity issues
     * Coverage: WAN, LAN, VPN, network security
     * SLA: 95% resolution within 2 hours for critical network issues
     */
    NETWORK("NETWORK", "Network", "Network infrastructure, connectivity issues"),
    
    /**
     * Database Team
     * Responsibilities: Database administration, performance optimization
     * Coverage: Database maintenance, backup, recovery, performance tuning
     * SLA: 90% resolution within 4 hours for database issues
     */
    DATABASE("DATABASE", "Database", "Database administration, performance optimization"),
    
    /**
     * General IT Support
     * Responsibilities: General IT support and user assistance
     * Coverage: Basic troubleshooting, user training, general inquiries
     * SLA: 80% resolution within 1 business day
     */
    GENERAL_IT("GENERAL_IT", "General IT Support", "General IT support and user assistance");
    
    private final String code;
    private final String displayName;
    private final String description;
    
    /**
     * Constructor for DepartmentType enum
     * 
     * @param code The department type code
     * @param displayName The display name for the department type
     * @param description The description of the department type
     */
    DepartmentType(String code, String displayName, String description) {
        this.code = code;
        this.displayName = displayName;
        this.description = description;
    }
    
    /**
     * Get the department type code
     * 
     * @return The department type code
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
     * Get the description
     * 
     * @return The description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Get department type by code
     * 
     * @param code The department type code
     * @return The DepartmentType enum value
     * @throws IllegalArgumentException if code is not found
     */
    public static DepartmentType fromCode(String code) {
        for (DepartmentType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid department type code: " + code);
    }
    
    /**
     * Get department type by display name
     * 
     * @param displayName The display name
     * @return The DepartmentType enum value
     * @throws IllegalArgumentException if display name is not found
     */
    public static DepartmentType fromDisplayName(String displayName) {
        for (DepartmentType type : values()) {
            if (type.displayName.equals(displayName)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid department type display name: " + displayName);
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}
