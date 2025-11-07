package com.gvkss.patil.ticket_service.dto;

import lombok.*;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for returning comment information.
 * Used in API responses for comment operations.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentResponse {
    
    /**
     * Unique identifier for the comment
     */
    private Long id;
    
    /**
     * ID of the ticket this comment belongs to
     */
    private Long ticketId;
    
    /**
     * ID of the user who created the comment
     */
    private Long userId;
    
    /**
     * Full name of the user who created the comment
     */
    private String userName;
    
    /**
     * Email of the user who created the comment
     */
    private String userEmail;
    
    /**
     * The comment text content
     */
    private String commentText;
    
    /**
     * Whether this is an internal note (staff only)
     */
    private Boolean isInternal;
    
    /**
     * Timestamp when the comment was created
     */
    private LocalDateTime createdAt;
    
    /**
     * Timestamp when the comment was last updated
     */
    private LocalDateTime updatedAt;
    
    /**
     * Soft delete timestamp - null if not deleted
     */
    private LocalDateTime deletedAt;
    
    /**
     * Whether the comment is deleted
     */
    private boolean isDeleted;
}

