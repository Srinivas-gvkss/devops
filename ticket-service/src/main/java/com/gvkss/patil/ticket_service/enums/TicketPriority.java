package com.gvkss.patil.ticket_service.enums;

/**
 * Enumeration for ticket priorities in the IT Support Ticketing System.
 * Defines the urgency and importance levels of support tickets.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
public enum TicketPriority {
    
    /**
     * Low priority - Non-urgent issues that can be addressed when time permits
     */
    LOW("Low", "Non-urgent issue, can be addressed when time permits", 1, 72),
    
    /**
     * Medium priority - Standard issues with normal business impact
     */
    MEDIUM("Medium", "Standard issue with normal business impact", 2, 24),
    
    /**
     * High priority - Important issues that need prompt attention
     */
    HIGH("High", "Important issue requiring prompt attention", 3, 8),
    
    /**
     * Critical priority - Urgent issues causing significant business impact
     */
    CRITICAL("Critical", "Critical issue causing significant business impact", 4, 2);
    
    private final String displayName;
    private final String description;
    private final int level;
    private final int slaHours; // Service Level Agreement in hours
    
    TicketPriority(String displayName, String description, int level, int slaHours) {
        this.displayName = displayName;
        this.description = description;
        this.level = level;
        this.slaHours = slaHours;
    }
    
    /**
     * Get the display name of the priority
     * 
     * @return The display name
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Get the description of the priority
     * 
     * @return The description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Get the numerical level of the priority (1-4, where 4 is highest)
     * 
     * @return The priority level
     */
    public int getLevel() {
        return level;
    }
    
    /**
     * Get the SLA response time in hours
     * 
     * @return The SLA hours
     */
    public int getSlaHours() {
        return slaHours;
    }
    
    /**
     * Check if this priority is higher than another priority
     * 
     * @param other The other priority to compare
     * @return true if this priority is higher
     */
    public boolean isHigherThan(TicketPriority other) {
        return this.level > other.level;
    }
    
    /**
     * Check if this priority is lower than another priority
     * 
     * @param other The other priority to compare
     * @return true if this priority is lower
     */
    public boolean isLowerThan(TicketPriority other) {
        return this.level < other.level;
    }
    
    /**
     * Get priority by level
     * 
     * @param level The priority level (1-4)
     * @return The corresponding priority
     * @throws IllegalArgumentException if level is invalid
     */
    public static TicketPriority fromLevel(int level) {
        for (TicketPriority priority : values()) {
            if (priority.level == level) {
                return priority;
            }
        }
        throw new IllegalArgumentException("Invalid priority level: " + level);
    }
    
    /**
     * Get CSS class for UI styling based on priority
     * 
     * @return CSS class name
     */
    public String getCssClass() {
        switch (this) {
            case LOW:
                return "priority-low";
            case MEDIUM:
                return "priority-medium";
            case HIGH:
                return "priority-high";
            case CRITICAL:
                return "priority-critical";
            default:
                return "priority-default";
        }
    }
    
    /**
     * Get color code for UI representation
     * 
     * @return Color code (hex)
     */
    public String getColorCode() {
        switch (this) {
            case LOW:
                return "#22C55E"; // Green
            case MEDIUM:
                return "#F59E0B"; // Yellow
            case HIGH:
                return "#EF4444"; // Red
            case CRITICAL:
                return "#7C2D12"; // Dark Red
            default:
                return "#6B7280"; // Gray
        }
    }
}
