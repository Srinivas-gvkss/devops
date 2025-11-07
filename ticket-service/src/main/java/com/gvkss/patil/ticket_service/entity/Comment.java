package com.gvkss.patil.ticket_service.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

/**
 * Comment entity representing comments and internal notes on tickets.
 * Supports both public comments visible to all users and internal notes visible only to staff.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Entity
@Table(name = "ticket_comments",
       indexes = {
           @Index(name = "idx_comments_ticket_id", columnList = "ticket_id"),
           @Index(name = "idx_comments_user_id", columnList = "user_id"),
           @Index(name = "idx_comments_created_at", columnList = "created_at DESC"),
           @Index(name = "idx_comments_deleted_at", columnList = "deleted_at")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Comment {
    
    /**
     * Unique identifier for the comment
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * Reference to the ticket this comment belongs to
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;
    
    /**
     * ID of the user who created the comment (from user service)
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    /**
     * User's full name (denormalized for performance)
     */
    @Column(name = "user_name", length = 200)
    private String userName;
    
    /**
     * User's email (denormalized for performance)
     */
    @Column(name = "user_email", length = 255)
    private String userEmail;
    
    /**
     * The actual comment text
     */
    @Column(name = "comment_text", columnDefinition = "TEXT", nullable = false)
    private String commentText;
    
    /**
     * Whether this is an internal note (visible only to staff) or public comment
     */
    @Column(name = "is_internal", nullable = false)
    @Builder.Default
    private Boolean isInternal = false;
    
    /**
     * Timestamp when the comment was created
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    /**
     * Timestamp when the comment was last updated
     */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    /**
     * Soft delete timestamp - null if not deleted
     */
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
    
    /**
     * ID of the user who created this comment
     */
    @Column(name = "created_by")
    private Long createdBy;
    
    /**
     * ID of the user who last updated this comment
     */
    @Column(name = "updated_by")
    private Long updatedBy;
    
    /**
     * Check if the comment is deleted
     * 
     * @return true if deleted
     */
    public boolean isDeleted() {
        return deletedAt != null;
    }
    
    /**
     * Soft delete the comment
     * 
     * @param deletedBy The ID of the user deleting the comment
     */
    public void softDelete(Long deletedBy) {
        this.deletedAt = LocalDateTime.now();
        this.updatedBy = deletedBy;
    }
}

