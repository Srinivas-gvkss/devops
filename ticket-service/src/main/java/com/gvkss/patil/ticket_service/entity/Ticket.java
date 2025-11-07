package com.gvkss.patil.ticket_service.entity;

import com.gvkss.patil.ticket_service.enums.TicketCategory;
import com.gvkss.patil.ticket_service.enums.TicketPriority;
import com.gvkss.patil.ticket_service.enums.TicketStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Ticket entity representing support tickets in the IT Support Ticketing System.
 * This entity stores ticket information, status, and relationships to users and departments.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Entity
@Table(name = "tickets", 
       uniqueConstraints = {
           @UniqueConstraint(columnNames = "ticket_number")
       },
       indexes = {
           @Index(name = "idx_tickets_created_by", columnList = "created_by"),
           @Index(name = "idx_tickets_assigned_to", columnList = "assigned_to"),
           @Index(name = "idx_tickets_status", columnList = "status"),
           @Index(name = "idx_tickets_priority", columnList = "priority"),
           @Index(name = "idx_tickets_category", columnList = "category"),
           @Index(name = "idx_tickets_department_id", columnList = "department_id"),
           @Index(name = "idx_tickets_created_at", columnList = "created_at"),
           @Index(name = "idx_tickets_due_date", columnList = "due_date")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket {
    
    /**
     * Unique identifier for the ticket
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * Unique ticket number (e.g., TKT-2024-001)
     */
    @NotBlank(message = "Ticket number is required")
    @Size(max = 50, message = "Ticket number must not exceed 50 characters")
    @Column(name = "ticket_number", nullable = false, unique = true, length = 50)
    private String ticketNumber;
    
    /**
     * Ticket title/subject
     */
    @NotBlank(message = "Ticket title is required")
    @Size(min = 5, max = 200, message = "Ticket title must be between 5 and 200 characters")
    @Column(name = "title", nullable = false, length = 200)
    private String title;
    
    /**
     * Detailed description of the issue
     */
    @NotBlank(message = "Ticket description is required")
    @Size(min = 10, max = 5000, message = "Ticket description must be between 10 and 5000 characters")
    @Column(name = "description", nullable = false, length = 5000)
    private String description;
    
    /**
     * Current status of the ticket
     */
    @NotNull(message = "Ticket status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private TicketStatus status = TicketStatus.OPEN;
    
    /**
     * Priority level of the ticket
     */
    @NotNull(message = "Ticket priority is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    @Builder.Default
    private TicketPriority priority = TicketPriority.MEDIUM;
    
    /**
     * Category of the ticket
     */
    @NotNull(message = "Ticket category is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private TicketCategory category;
    
    /**
     * ID of the user who created the ticket (from user service)
     */
    @NotNull(message = "Created by user ID is required")
    @Column(name = "created_by", nullable = false)
    private Long createdBy;
    
    /**
     * ID of the user assigned to handle the ticket (from user service)
     */
    @Column(name = "assigned_to")
    private Long assignedTo;
    
    /**
     * ID of the department handling the ticket (from user service)
     */
    @Column(name = "department_id")
    private Long departmentId;
    
    /**
     * Due date for ticket resolution
     */
    @Column(name = "due_date")
    private LocalDateTime dueDate;
    
    /**
     * Date when the ticket was resolved
     */
    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;
    
    /**
     * Date when the ticket was closed
     */
    @Column(name = "closed_at")
    private LocalDateTime closedAt;
    
    /**
     * ID of the user who resolved the ticket
     */
    @Column(name = "resolved_by")
    private Long resolvedBy;
    
    /**
     * ID of the user who closed the ticket
     */
    @Column(name = "closed_by")
    private Long closedBy;
    
    /**
     * Additional notes or comments
     */
    @Size(max = 2000, message = "Notes must not exceed 2000 characters")
    @Column(name = "notes", length = 2000)
    private String notes;
    
    /**
     * Number of times the ticket has been escalated
     */
    @Builder.Default
    @Column(name = "escalation_count", nullable = false)
    private Integer escalationCount = 0;
    
    /**
     * Customer satisfaction rating (1-5)
     */
    @Column(name = "satisfaction_rating")
    private Integer satisfactionRating;
    
    /**
     * Customer feedback
     */
    @Size(max = 1000, message = "Customer feedback must not exceed 1000 characters")
    @Column(name = "customer_feedback", length = 1000)
    private String customerFeedback;
    
    /**
     * Whether the ticket is flagged for attention
     */
    @Builder.Default
    @Column(name = "is_flagged", nullable = false)
    private Boolean isFlagged = false;
    
    /**
     * Source of the ticket (WEB, EMAIL, PHONE, etc.)
     */
    @Size(max = 50, message = "Source must not exceed 50 characters")
    @Column(name = "source", length = 50)
    @Builder.Default
    private String source = "WEB";
    
    /**
     * Sub-category for more specific issue classification
     */
    @Size(max = 100, message = "Sub-category must not exceed 100 characters")
    @Column(name = "sub_category", length = 100)
    private String subCategory;
    
    /**
     * User's full name (for display and reference)
     */
    @Size(max = 200, message = "User name must not exceed 200 characters")
    @Column(name = "user_name", length = 200)
    private String userName;
    
    /**
     * User's employee ID
     */
    @Size(max = 50, message = "Employee ID must not exceed 50 characters")
    @Column(name = "employee_id", length = 50)
    private String employeeId;
    
    /**
     * User's position/role in the organization
     */
    @Size(max = 100, message = "Position must not exceed 100 characters")
    @Column(name = "position", length = 100)
    private String position;
    
    /**
     * Plant location identifier
     */
    @Size(max = 50, message = "Plant location must not exceed 50 characters")
    @Column(name = "plant_location", length = 50)
    private String plantLocation;
    
    /**
     * Timestamp when the ticket was created
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * Timestamp when the ticket was last updated
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    /**
     * ID of the user who last updated the ticket
     */
    @Column(name = "updated_by")
    private Long updatedBy;
    
    /**
     * Check if the ticket is active (requires action)
     * 
     * @return true if the ticket is active
     */
    public boolean isActive() {
        return status != null && status.isActive();
    }
    
    /**
     * Check if the ticket is overdue
     * 
     * @return true if the ticket is overdue
     */
    public boolean isOverdue() {
        return dueDate != null && LocalDateTime.now().isAfter(dueDate) && isActive();
    }
    
    /**
     * Check if the ticket can be assigned
     * 
     * @return true if the ticket can be assigned
     */
    public boolean canBeAssigned() {
        return status != null && status.canAssign();
    }
    
    /**
     * Check if the ticket can be closed
     * 
     * @return true if the ticket can be closed
     */
    public boolean canBeClosed() {
        return status != null && status.canClose();
    }
    
    /**
     * Check if the ticket can be reopened
     * 
     * @return true if the ticket can be reopened
     */
    public boolean canBeReopened() {
        return status != null && status.canReopen();
    }
    
    /**
     * Update the ticket status and set appropriate timestamps
     * 
     * @param newStatus The new status
     * @param updatedBy The user making the update
     */
    public void updateStatus(TicketStatus newStatus, Long updatedBy) {
        if (this.status != null && !this.status.canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                String.format("Cannot transition from %s to %s", this.status, newStatus)
            );
        }
        
        this.status = newStatus;
        this.updatedBy = updatedBy;
        
        // Set appropriate timestamps
        if (newStatus == TicketStatus.RESOLVED) {
            this.resolvedAt = LocalDateTime.now();
            this.resolvedBy = updatedBy;
        } else if (newStatus == TicketStatus.CLOSED) {
            this.closedAt = LocalDateTime.now();
            this.closedBy = updatedBy;
            if (this.resolvedAt == null) {
                this.resolvedAt = LocalDateTime.now();
                this.resolvedBy = updatedBy;
            }
        }
    }
    
    /**
     * Assign the ticket to a user
     * 
     * @param assigneeId The ID of the user to assign the ticket to
     * @param assignedBy The ID of the user making the assignment
     */
    public void assignTo(Long assigneeId, Long assignedBy) {
        if (!canBeAssigned()) {
            throw new IllegalStateException("Ticket cannot be assigned in current status: " + this.status);
        }
        
        this.assignedTo = assigneeId;
        this.updatedBy = assignedBy;
        
        // Auto-transition to IN_PROGRESS if currently OPEN
        if (this.status == TicketStatus.OPEN) {
            this.status = TicketStatus.IN_PROGRESS;
        }
    }
    
    /**
     * Escalate the ticket
     * 
     * @param escalatedBy The ID of the user escalating the ticket
     */
    public void escalate(Long escalatedBy) {
        this.escalationCount++;
        this.updatedBy = escalatedBy;
        this.isFlagged = true;
        
        // Increase priority if not already at maximum
        if (this.priority != TicketPriority.CRITICAL) {
            TicketPriority[] priorities = TicketPriority.values();
            for (int i = 0; i < priorities.length - 1; i++) {
                if (priorities[i] == this.priority) {
                    this.priority = priorities[i + 1];
                    break;
                }
            }
        }
    }
    
    /**
     * Calculate resolution time in hours
     * 
     * @return Resolution time in hours, or null if not resolved
     */
    public Long getResolutionTimeHours() {
        if (resolvedAt == null) {
            return null;
        }
        
        return java.time.Duration.between(createdAt, resolvedAt).toHours();
    }
    
    /**
     * Get the age of the ticket in hours
     * 
     * @return Age in hours
     */
    public long getAgeHours() {
        return java.time.Duration.between(createdAt, LocalDateTime.now()).toHours();
    }
    
    /**
     * Generate a display summary of the ticket
     * 
     * @return Ticket summary string
     */
    public String getDisplaySummary() {
        return String.format("%s - %s [%s]", ticketNumber, title, status.getDisplayName());
    }
}
