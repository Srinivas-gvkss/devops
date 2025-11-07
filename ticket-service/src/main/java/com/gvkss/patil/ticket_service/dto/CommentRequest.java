package com.gvkss.patil.ticket_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Data Transfer Object for creating or updating a comment.
 * Used in request body for comment operations.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentRequest {
    
    /**
     * The comment text content
     */
    @NotBlank(message = "Comment text is required")
    @Size(min = 1, max = 5000, message = "Comment must be between 1 and 5000 characters")
    private String commentText;
    
    /**
     * Whether this is an internal note (staff only) or public comment
     * Defaults to false (public comment)
     */
    @Builder.Default
    private Boolean isInternal = false;
}

