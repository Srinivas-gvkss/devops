package com.gvkss.patil.ticket_service.dto;

import com.gvkss.patil.ticket_service.enums.TicketCategory;
import com.gvkss.patil.ticket_service.enums.TicketPriority;
import com.gvkss.patil.ticket_service.enums.TicketStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for creating and updating tickets.
 * Contains validation rules for ticket creation and updates.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketRequest {
    
    /**
     * Ticket title/subject
     */
    @NotBlank(message = "Ticket title is required")
    @Size(min = 5, max = 200, message = "Ticket title must be between 5 and 200 characters")
    private String title;
    
    /**
     * Detailed description of the issue
     */
    @NotBlank(message = "Ticket description is required")
    @Size(min = 10, max = 5000, message = "Ticket description must be between 10 and 5000 characters")
    private String description;
    
    /**
     * Priority level of the ticket
     */
    private TicketPriority priority;
    
    /**
     * Category of the ticket
     */
    @NotNull(message = "Ticket category is required")
    private TicketCategory category;
    
    /**
     * ID of the department handling the ticket (optional)
     */
    private Long departmentId;
    
    /**
     * Additional notes or comments (optional)
     */
    @Size(max = 2000, message = "Notes must not exceed 2000 characters")
    private String notes;
    
    /**
     * Source of the ticket (optional, defaults to WEB)
     */
    @Size(max = 50, message = "Source must not exceed 50 characters")
    private String source;
    
    /**
     * Sub-category for more specific categorization
     */
    @Size(max = 100, message = "Sub-category must not exceed 100 characters")
    private String subCategory;
    
    /**
     * User's full name (for display purposes)
     */
    @Size(max = 200, message = "User name must not exceed 200 characters")
    private String userName;
    
    /**
     * User's employee ID
     */
    @Size(max = 50, message = "Employee ID must not exceed 50 characters")
    private String employeeId;
    
    /**
     * User's position/role
     */
    @Size(max = 100, message = "Position must not exceed 100 characters")
    private String position;
    
    /**
     * Plant location identifier
     */
    @Size(max = 50, message = "Plant location must not exceed 50 characters")
    private String plantLocation;
    
    // Fields for update operations only
    
    /**
     * Status (for updates only)
     */
    private TicketStatus status;
    
    /**
     * Assigned user ID (for updates only)
     */
    private Long assignedTo;
    
    /**
     * Customer satisfaction rating (for closure updates)
     */
    private Integer satisfactionRating;
    
    /**
     * Customer feedback (for closure updates)
     */
    @Size(max = 1000, message = "Customer feedback must not exceed 1000 characters")
    private String customerFeedback;
    
    /**
     * Whether the ticket should be flagged
     */
    private Boolean isFlagged;
    
    /**
     * Get priority or default to MEDIUM if not specified
     * 
     * @return The priority
     */
    public TicketPriority getPriorityOrDefault() {
        return priority != null ? priority : TicketPriority.MEDIUM;
    }
    
    /**
     * Get source or default to WEB if not specified
     * 
     * @return The source
     */
    public String getSourceOrDefault() {
        return source != null && !source.trim().isEmpty() ? source : "WEB";
    }
    
    /**
     * Check if this is a creation request (no status specified)
     * 
     * @return true if this is a creation request
     */
    public boolean isCreationRequest() {
        return status == null;
    }
    
    /**
     * Check if this is an update request (status specified)
     * 
     * @return true if this is an update request
     */
    public boolean isUpdateRequest() {
        return status != null;
    }
    
    /**
     * Check if assignment is being updated
     * 
     * @return true if assignment is being updated
     */
    public boolean isAssignmentUpdate() {
        return assignedTo != null;
    }
    
    /**
     * Check if this is a closure request
     * 
     * @return true if this is a closure request
     */
    public boolean isClosureRequest() {
        return status == TicketStatus.CLOSED || status == TicketStatus.RESOLVED;
    }
    
    /**
     * Validate request for creation
     * 
     * @throws IllegalArgumentException if validation fails
     */
    public void validateForCreation() {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title is required for ticket creation");
        }
        
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description is required for ticket creation");
        }
        
        if (category == null) {
            throw new IllegalArgumentException("Category is required for ticket creation");
        }
        
        // Status should not be set for creation
        if (status != null) {
            throw new IllegalArgumentException("Status cannot be set during ticket creation");
        }
        
        // Validate user information if provided
        if (userName != null && userName.trim().isEmpty()) {
            throw new IllegalArgumentException("User name cannot be empty if provided");
        }
        
        if (employeeId != null && employeeId.trim().isEmpty()) {
            throw new IllegalArgumentException("Employee ID cannot be empty if provided");
        }
        
        if (position != null && position.trim().isEmpty()) {
            throw new IllegalArgumentException("Position cannot be empty if provided");
        }
        
        if (plantLocation != null && plantLocation.trim().isEmpty()) {
            throw new IllegalArgumentException("Plant location cannot be empty if provided");
        }
    }
    
    /**
     * Validate request for update
     * 
     * @throws IllegalArgumentException if validation fails
     */
    public void validateForUpdate() {
        // At least one field should be present for update
        if (title == null && description == null && priority == null && 
            status == null && assignedTo == null && notes == null && 
            satisfactionRating == null && customerFeedback == null && 
            isFlagged == null && departmentId == null) {
            throw new IllegalArgumentException("At least one field must be provided for update");
        }
        
        // Validate satisfaction rating if provided
        if (satisfactionRating != null && (satisfactionRating < 1 || satisfactionRating > 5)) {
            throw new IllegalArgumentException("Satisfaction rating must be between 1 and 5");
        }
        
        // Customer feedback should only be provided with satisfaction rating
        if (customerFeedback != null && !customerFeedback.trim().isEmpty() && satisfactionRating == null) {
            throw new IllegalArgumentException("Customer feedback can only be provided with satisfaction rating");
        }
    }
}
