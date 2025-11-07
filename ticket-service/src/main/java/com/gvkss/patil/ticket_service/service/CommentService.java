package com.gvkss.patil.ticket_service.service;

import com.gvkss.patil.ticket_service.dto.CommentRequest;
import com.gvkss.patil.ticket_service.dto.CommentResponse;
import com.gvkss.patil.ticket_service.entity.Comment;
import com.gvkss.patil.ticket_service.entity.Ticket;
import com.gvkss.patil.ticket_service.exception.TicketNotFoundException;
import com.gvkss.patil.ticket_service.repository.CommentRepository;
import com.gvkss.patil.ticket_service.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for comment operations.
 * Handles business logic for comment management including creation, retrieval, update, and deletion.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CommentService {
    
    private final CommentRepository commentRepository;
    private final TicketRepository ticketRepository;
    
    /**
     * Add a comment to a ticket
     * 
     * @param ticketId Ticket ID
     * @param request Comment request
     * @param userId ID of the user adding the comment
     * @param userName Full name of the user
     * @param userEmail Email of the user
     * @return Created comment response
     * @throws TicketNotFoundException if ticket not found
     */
    public CommentResponse addComment(Long ticketId, CommentRequest request, Long userId, String userName, String userEmail) {
        log.info("Adding comment to ticket: {} by user: {}", ticketId, userId);
        
        // Validate ticket exists
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new TicketNotFoundException("Ticket not found with id: " + ticketId));
        
        // Build comment entity
        Comment comment = Comment.builder()
            .ticket(ticket)
            .userId(userId)
            .userName(userName)
            .userEmail(userEmail)
            .commentText(request.getCommentText().trim())
            .isInternal(request.getIsInternal() != null ? request.getIsInternal() : false)
            .createdBy(userId)
            .build();
        
        // Save comment
        Comment savedComment = commentRepository.save(comment);
        
        log.info("Comment added successfully: {} to ticket: {}", savedComment.getId(), ticketId);
        
        return convertToResponse(savedComment);
    }
    
    /**
     * Get all comments for a ticket
     * 
     * @param ticketId Ticket ID
     * @param includeInternal Whether to include internal notes
     * @return List of comments
     */
    @Transactional(readOnly = true)
    public List<CommentResponse> getTicketComments(Long ticketId, boolean includeInternal) {
        log.debug("Getting comments for ticket: {}, includeInternal: {}", ticketId, includeInternal);
        
        List<Comment> comments = includeInternal 
            ? commentRepository.findActiveCommentsByTicketId(ticketId)
            : commentRepository.findPublicCommentsByTicketId(ticketId);
        
        return comments.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * Get comment by ID
     * 
     * @param commentId Comment ID
     * @return Comment response
     * @throws RuntimeException if comment not found
     */
    @Transactional(readOnly = true)
    public CommentResponse getCommentById(Long commentId) {
        log.debug("Getting comment by ID: {}", commentId);
        
        Comment comment = commentRepository.findActiveById(commentId)
            .orElseThrow(() -> new RuntimeException("Comment not found with id: " + commentId));
        
        return convertToResponse(comment);
    }
    
    /**
     * Update a comment
     * Only the creator can update their own comment
     * 
     * @param commentId Comment ID
     * @param request Comment update request
     * @param userId ID of the user updating the comment
     * @return Updated comment response
     * @throws RuntimeException if comment not found or user not authorized
     */
    public CommentResponse updateComment(Long commentId, CommentRequest request, Long userId) {
        log.info("Updating comment: {} by user: {}", commentId, userId);
        
        Comment comment = commentRepository.findActiveById(commentId)
            .orElseThrow(() -> new RuntimeException("Comment not found with id: " + commentId));
        
        // Only creator can update their own comment
        if (!comment.getUserId().equals(userId)) {
            throw new RuntimeException("You can only update your own comments");
        }
        
        // Update fields
        comment.setCommentText(request.getCommentText().trim());
        if (request.getIsInternal() != null) {
            comment.setIsInternal(request.getIsInternal());
        }
        comment.setUpdatedBy(userId);
        
        Comment updatedComment = commentRepository.save(comment);
        
        log.info("Comment updated successfully: {}", commentId);
        
        return convertToResponse(updatedComment);
    }
    
    /**
     * Delete a comment (soft delete)
     * Only admins or the creator can delete a comment
     * 
     * @param commentId Comment ID
     * @param userId ID of the user deleting the comment
     * @throws RuntimeException if comment not found
     */
    public void deleteComment(Long commentId, Long userId) {
        log.info("Deleting comment: {} by user: {}", commentId, userId);
        
        Comment comment = commentRepository.findActiveById(commentId)
            .orElseThrow(() -> new RuntimeException("Comment not found with id: " + commentId));
        
        // Soft delete
        comment.softDelete(userId);
        commentRepository.save(comment);
        
        log.info("Comment deleted successfully: {}", commentId);
    }
    
    /**
     * Get comment count for a ticket
     * 
     * @param ticketId Ticket ID
     * @param includeInternal Whether to include internal notes
     * @return Comment count
     */
    @Transactional(readOnly = true)
    public Long getCommentCount(Long ticketId, boolean includeInternal) {
        log.debug("Getting comment count for ticket: {}, includeInternal: {}", ticketId, includeInternal);
        
        return includeInternal 
            ? commentRepository.countActiveCommentsByTicketId(ticketId)
            : commentRepository.countPublicCommentsByTicketId(ticketId);
    }
    
    /**
     * Get comments by user
     * 
     * @param userId User ID
     * @return List of user's comments
     */
    @Transactional(readOnly = true)
    public List<CommentResponse> getUserComments(Long userId) {
        log.debug("Getting comments for user: {}", userId);
        
        List<Comment> comments = commentRepository.findActiveCommentsByUserId(userId);
        
        return comments.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * Convert Comment entity to CommentResponse DTO
     * 
     * @param comment Comment entity
     * @return CommentResponse DTO
     */
    private CommentResponse convertToResponse(Comment comment) {
        return CommentResponse.builder()
            .id(comment.getId())
            .ticketId(comment.getTicket().getId())
            .userId(comment.getUserId())
            .userName(comment.getUserName())
            .userEmail(comment.getUserEmail())
            .commentText(comment.getCommentText())
            .isInternal(comment.getIsInternal())
            .createdAt(comment.getCreatedAt())
            .updatedAt(comment.getUpdatedAt())
            .deletedAt(comment.getDeletedAt())
            .isDeleted(comment.isDeleted())
            .build();
    }
}

