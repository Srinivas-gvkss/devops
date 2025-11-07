package com.gvkss.patil.ticket_service.enums;

/**
 * Enumeration for ticket categories in the IT Support Ticketing System.
 * Defines the types of support requests that can be made.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
public enum TicketCategory {
    
    /**
     * IT Infrastructure - Hardware and infrastructure issues
     */
    INFRASTRUCTURE("IT Infrastructure", "Hardware and infrastructure issues", "computer", "blue", "IT_DEPT"),
    
    /**
     * IT Applications - Business application issues
     */
    APPLICATIONS("IT Applications", "Business application issues", "database", "green", "APP_DEPT"),
    
    /**
     * IT Network - Network connectivity issues
     */
    NETWORK("IT Network", "Network connectivity issues", "network", "indigo", "NETWORK_DEPT"),
    
    /**
     * IT Security - Security-related incidents
     */
    SECURITY("IT Security", "Security-related incidents", "shield", "red", "SECURITY_DEPT"),
    
    /**
     * SAP Related - SAP system issues
     */
    SAP("SAP Related", "SAP system issues", "database", "orange", "SAP_DEPT"),
    
    /**
     * Partners - Partner provided systems and services
     */
    PARTNERS("Partners", "Partner provided systems and services", "users", "teal", "PARTNERS_DEPT"),
    
    /**
     * 3rd Party Systems - Purchased systems and services
     */
    THIRD_PARTY_SYSTEMS("3rd Party Systems", "Systems and services purchased from 3rd Party", "briefcase", "purple", "THIRD_PARTY_DEPT");
    
    private final String displayName;
    private final String description;
    private final String icon;
    private final String color;
    private final String defaultDepartment;
    
    TicketCategory(String displayName, String description, String icon, String color, String defaultDepartment) {
        this.displayName = displayName;
        this.description = description;
        this.icon = icon;
        this.color = color;
        this.defaultDepartment = defaultDepartment;
    }
    
    /**
     * Get the display name of the category
     * 
     * @return The display name
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Get the description of the category
     * 
     * @return The description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Get the icon name for UI representation
     * 
     * @return The icon name
     */
    public String getIcon() {
        return icon;
    }
    
    /**
     * Get the color for UI representation
     * 
     * @return The color
     */
    public String getColor() {
        return color;
    }
    
    /**
     * Get the default department code for this category
     * 
     * @return The default department code
     */
    public String getDefaultDepartment() {
        return defaultDepartment;
    }
    
    /**
     * Get the default priority for this category
     * 
     * @return The default priority
     */
    public TicketPriority getDefaultPriority() {
        switch (this) {
            case SECURITY:
                return TicketPriority.HIGH;
            case INFRASTRUCTURE:
            case SAP:
            case NETWORK:
            case PARTNERS:
            case THIRD_PARTY_SYSTEMS:
                return TicketPriority.MEDIUM;
            case APPLICATIONS:
                return TicketPriority.LOW;
            default:
                return TicketPriority.MEDIUM;
        }
    }
    
    /**
     * Get typical SLA hours for this category
     * 
     * @return SLA hours
     */
    public int getTypicalSlaHours() {
        switch (this) {
            case SECURITY:
                return 4; // 4 hours for security issues
            case INFRASTRUCTURE:
            case SAP:
            case NETWORK:
            case PARTNERS:
            case THIRD_PARTY_SYSTEMS:
                return 8; // 8 hours for technical issues
            case APPLICATIONS:
                return 24; // 24 hours for application issues
            default:
                return 24;
        }
    }
    
    /**
     * Check if this category requires immediate attention
     * 
     * @return true if requires immediate attention
     */
    public boolean requiresImmediateAttention() {
        return this == SECURITY;
    }
    
    /**
     * Check if this category allows file attachments
     * 
     * @return true if file attachments are allowed
     */
    public boolean allowsAttachments() {
        // All categories allow attachments
        return true;
    }
    
    /**
     * Get CSS class for UI styling
     * 
     * @return CSS class name
     */
    public String getCssClass() {
        return "category-" + this.name().toLowerCase().replace("_", "-");
    }
    
    /**
     * Get color code for UI representation
     * 
     * @return Color code (hex)
     */
    public String getColorCode() {
        switch (this.color) {
            case "blue":
                return "#3B82F6";
            case "green":
                return "#10B981";
            case "purple":
                return "#8B5CF6";
            case "gray":
                return "#6B7280";
            case "red":
                return "#EF4444";
            case "orange":
                return "#F59E0B";
            case "indigo":
                return "#6366F1";
            case "teal":
                return "#14B8A6";
            default:
                return "#6B7280";
        }
    }
}
