package com.gvkss.patil.ticket_service.dto;

import com.gvkss.patil.ticket_service.enums.TicketCategory;
import com.gvkss.patil.ticket_service.enums.TicketPriority;
import com.gvkss.patil.ticket_service.enums.TicketStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for ticket responses.
 * Contains all ticket information returned to clients.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketResponse {
    
    /**
     * Unique identifier for the ticket
     */
    private Long id;
    
    /**
     * Unique ticket number (e.g., TKT-2024-001)
     */
    private String ticketNumber;
    
    /**
     * Ticket title/subject
     */
    private String title;
    
    /**
     * Detailed description of the issue
     */
    private String description;
    
    /**
     * Current status of the ticket
     */
    private TicketStatus status;
    
    /**
     * Priority level of the ticket
     */
    private TicketPriority priority;
    
    /**
     * Category of the ticket
     */
    private TicketCategory category;
    
    /**
     * ID of the user who created the ticket
     */
    private Long createdBy;
    
    /**
     * Name of the user who created the ticket (from user service)
     */
    private String createdByName;
    
    /**
     * ID of the user assigned to handle the ticket
     */
    private Long assignedTo;
    
    /**
     * Name of the user assigned to handle the ticket (from user service)
     */
    private String assignedToName;
    
    /**
     * ID of the department handling the ticket
     */
    private Long departmentId;
    
    /**
     * Name of the department handling the ticket (from user service)
     */
    private String departmentName;
    
    /**
     * Due date for ticket resolution
     */
    private LocalDateTime dueDate;
    
    /**
     * Date when the ticket was resolved
     */
    private LocalDateTime resolvedAt;
    
    /**
     * Date when the ticket was closed
     */
    private LocalDateTime closedAt;
    
    /**
     * ID of the user who resolved the ticket
     */
    private Long resolvedBy;
    
    /**
     * Name of the user who resolved the ticket
     */
    private String resolvedByName;
    
    /**
     * ID of the user who closed the ticket
     */
    private Long closedBy;
    
    /**
     * Name of the user who closed the ticket
     */
    private String closedByName;
    
    /**
     * Additional notes or comments
     */
    private String notes;
    
    /**
     * Number of times the ticket has been escalated
     */
    private Integer escalationCount;
    
    /**
     * Customer satisfaction rating (1-5)
     */
    private Integer satisfactionRating;
    
    /**
     * Customer feedback
     */
    private String customerFeedback;
    
    /**
     * Whether the ticket is flagged for attention
     */
    private Boolean isFlagged;
    
    /**
     * Source of the ticket (WEB, EMAIL, PHONE, etc.)
     */
    private String source;
    
    /**
     * Sub-category for more specific issue classification
     */
    private String subCategory;
    
    /**
     * User's full name (for display purposes)
     */
    private String userName;
    
    /**
     * User's employee ID
     */
    private String employeeId;
    
    /**
     * User's position/role in the organization
     */
    private String position;
    
    /**
     * Plant location identifier
     */
    private String plantLocation;
    
    /**
     * Timestamp when the ticket was created
     */
    private LocalDateTime createdAt;
    
    /**
     * Timestamp when the ticket was last updated
     */
    private LocalDateTime updatedAt;
    
    /**
     * ID of the user who last updated the ticket
     */
    private Long updatedBy;
    
    /**
     * Name of the user who last updated the ticket
     */
    private String updatedByName;
    
    // Computed fields
    
    /**
     * Whether the ticket is active (requires action)
     */
    private Boolean isActive;
    
    /**
     * Whether the ticket is overdue
     */
    private Boolean isOverdue;
    
    /**
     * Age of the ticket in hours
     */
    private Long ageHours;
    
    /**
     * Resolution time in hours (if resolved)
     */
    private Long resolutionTimeHours;
    
    /**
     * Display summary of the ticket
     */
    private String displaySummary;
    
    /**
     * Status display information
     */
    private StatusInfo statusInfo;
    
    /**
     * Priority display information
     */
    private PriorityInfo priorityInfo;
    
    /**
     * Category display information
     */
    private CategoryInfo categoryInfo;
    
    /**
     * Nested class for status display information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusInfo {
        private String name;
        private String displayName;
        private String description;
        private String cssClass;
        private String colorCode;
        private Boolean isActive;
    }
    
    /**
     * Nested class for priority display information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PriorityInfo {
        private String name;
        private String displayName;
        private String description;
        private Integer level;
        private Integer slaHours;
        private String cssClass;
        private String colorCode;
    }
    
    /**
     * Nested class for category display information
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryInfo {
        private String name;
        private String displayName;
        private String description;
        private String icon;
        private String color;
        private String cssClass;
        private String colorCode;
    }
    
    /**
     * Helper method to create status info from enum
     * 
     * @param status The ticket status
     * @return Status info
     */
    public static StatusInfo createStatusInfo(TicketStatus status) {
        if (status == null) return null;
        
        return StatusInfo.builder()
                .name(status.name())
                .displayName(status.getDisplayName())
                .description(status.getDescription())
                .cssClass("status-" + status.name().toLowerCase().replace("_", "-"))
                .colorCode(getStatusColorCode(status))
                .isActive(status.isActive())
                .build();
    }
    
    /**
     * Helper method to create priority info from enum
     * 
     * @param priority The ticket priority
     * @return Priority info
     */
    public static PriorityInfo createPriorityInfo(TicketPriority priority) {
        if (priority == null) return null;
        
        return PriorityInfo.builder()
                .name(priority.name())
                .displayName(priority.getDisplayName())
                .description(priority.getDescription())
                .level(priority.getLevel())
                .slaHours(priority.getSlaHours())
                .cssClass(priority.getCssClass())
                .colorCode(priority.getColorCode())
                .build();
    }
    
    /**
     * Helper method to create category info from enum
     * 
     * @param category The ticket category
     * @return Category info
     */
    public static CategoryInfo createCategoryInfo(TicketCategory category) {
        if (category == null) return null;
        
        return CategoryInfo.builder()
                .name(category.name())
                .displayName(category.getDisplayName())
                .description(category.getDescription())
                .icon(category.getIcon())
                .color(category.getColor())
                .cssClass(category.getCssClass())
                .colorCode(category.getColorCode())
                .build();
    }
    
    /**
     * Get color code for ticket status
     * 
     * @param status The ticket status
     * @return Color code
     */
    private static String getStatusColorCode(TicketStatus status) {
        switch (status) {
            case OPEN:
                return "#EF4444"; // Red
            case IN_PROGRESS:
                return "#F59E0B"; // Yellow
            case RESOLVED:
                return "#10B981"; // Green
            case CLOSED:
                return "#6B7280"; // Gray
            case ON_HOLD:
                return "#8B5CF6"; // Purple
            case CANCELLED:
            case REJECTED:
                return "#374151"; // Dark Gray
            default:
                return "#6B7280"; // Gray
        }
    }
}
