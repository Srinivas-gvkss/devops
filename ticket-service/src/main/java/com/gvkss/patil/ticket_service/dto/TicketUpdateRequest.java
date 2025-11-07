package com.gvkss.patil.ticket_service.dto;

import com.gvkss.patil.ticket_service.enums.TicketCategory;
import com.gvkss.patil.ticket_service.enums.TicketPriority;
import com.gvkss.patil.ticket_service.enums.TicketStatus;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for updating tickets.
 * Contains validation rules for partial ticket updates.
 * All fields are optional to support partial updates.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketUpdateRequest {
    
    /**
     * Ticket title/subject
     */
    @Size(min = 5, max = 200, message = "Ticket title must be between 5 and 200 characters")
    private String title;
    
    /**
     * Detailed description of the issue
     */
    @Size(min = 10, max = 5000, message = "Ticket description must be between 10 and 5000 characters")
    private String description;
    
    /**
     * Priority level of the ticket
     */
    private TicketPriority priority;
    
    /**
     * Category of the ticket
     */
    private TicketCategory category;
    
    /**
     * Status of the ticket
     */
    private TicketStatus status;
    
    /**
     * Sub-category for more specific classification
     */
    @Size(max = 100, message = "Sub-category must not exceed 100 characters")
    private String subCategory;
    
    /**
     * User's full name
     */
    @Size(max = 200, message = "User name must not exceed 200 characters")
    private String userName;
    
    /**
     * Employee ID
     */
    @Size(max = 50, message = "Employee ID must not exceed 50 characters")
    private String employeeId;
    
    /**
     * User's position/role in the organization
     */
    @Size(max = 100, message = "Position must not exceed 100 characters")
    private String position;
    
    /**
     * Plant location where the user is located
     */
    @Size(max = 50, message = "Plant location must not exceed 50 characters")
    private String plantLocation;
    
    /**
     * Department ID where the ticket should be assigned
     */
    private Long departmentId;
    
    /**
     * User ID to assign the ticket to
     */
    private Long assignedTo;
    
    /**
     * Additional notes or comments
     */
    @Size(max = 2000, message = "Notes must not exceed 2000 characters")
    private String notes;
    
    /**
     * Customer satisfaction rating (1-5)
     */
    private Integer satisfactionRating;
    
    /**
     * Customer feedback
     */
    @Size(max = 1000, message = "Customer feedback must not exceed 1000 characters")
    private String customerFeedback;
    
    /**
     * Whether the ticket is flagged for attention
     */
    private Boolean isFlagged;
    
    /**
     * Source of the ticket (WEB, EMAIL, PHONE, etc.)
     */
    @Size(max = 20, message = "Source must not exceed 20 characters")
    private String source;
}
