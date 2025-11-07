package com.gvkss.patil.ticket_service.repository;

import com.gvkss.patil.ticket_service.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Comment entity.
 * Provides data access methods for comment operations.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    
    /**
     * Find all active (non-deleted) comments for a ticket, ordered by creation time
     * 
     * @param ticketId The ticket ID
     * @return List of active comments
     */
    @Query("SELECT c FROM Comment c WHERE c.ticket.id = :ticketId AND c.deletedAt IS NULL ORDER BY c.createdAt ASC")
    List<Comment> findActiveCommentsByTicketId(@Param("ticketId") Long ticketId);
    
    /**
     * Find all public (non-internal) active comments for a ticket
     * 
     * @param ticketId The ticket ID
     * @return List of public comments
     */
    @Query("SELECT c FROM Comment c WHERE c.ticket.id = :ticketId AND c.isInternal = false AND c.deletedAt IS NULL ORDER BY c.createdAt ASC")
    List<Comment> findPublicCommentsByTicketId(@Param("ticketId") Long ticketId);
    
    /**
     * Find an active comment by ID
     * 
     * @param id The comment ID
     * @return Optional containing the comment if found and not deleted
     */
    @Query("SELECT c FROM Comment c WHERE c.id = :id AND c.deletedAt IS NULL")
    Optional<Comment> findActiveById(@Param("id") Long id);
    
    /**
     * Count all active comments for a ticket
     * 
     * @param ticketId The ticket ID
     * @return Number of active comments
     */
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.ticket.id = :ticketId AND c.deletedAt IS NULL")
    Long countActiveCommentsByTicketId(@Param("ticketId") Long ticketId);
    
    /**
     * Count public (non-internal) active comments for a ticket
     * 
     * @param ticketId The ticket ID
     * @return Number of public comments
     */
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.ticket.id = :ticketId AND c.isInternal = false AND c.deletedAt IS NULL")
    Long countPublicCommentsByTicketId(@Param("ticketId") Long ticketId);
    
    /**
     * Find all comments by a specific user
     * 
     * @param userId The user ID
     * @return List of user's comments
     */
    @Query("SELECT c FROM Comment c WHERE c.userId = :userId AND c.deletedAt IS NULL ORDER BY c.createdAt DESC")
    List<Comment> findActiveCommentsByUserId(@Param("userId") Long userId);
    
    /**
     * Count comments created by a specific user
     * 
     * @param userId The user ID
     * @return Number of comments
     */
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.userId = :userId AND c.deletedAt IS NULL")
    Long countActiveCommentsByUserId(@Param("userId") Long userId);
}

