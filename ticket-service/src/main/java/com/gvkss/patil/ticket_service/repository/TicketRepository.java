package com.gvkss.patil.ticket_service.repository;

import com.gvkss.patil.ticket_service.entity.Ticket;
import com.gvkss.patil.ticket_service.enums.TicketCategory;
import com.gvkss.patil.ticket_service.enums.TicketPriority;
import com.gvkss.patil.ticket_service.enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Ticket entity operations.
 * Provides methods for querying tickets with various filters and conditions.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    /**
     * Find ticket by ticket number
     * 
     * @param ticketNumber The ticket number
     * @return Optional ticket
     */
    Optional<Ticket> findByTicketNumber(String ticketNumber);
    
    /**
     * Find tickets created by a specific user
     * 
     * @param createdBy The user ID
     * @param pageable Pagination information
     * @return Page of tickets
     */
    Page<Ticket> findByCreatedBy(Long createdBy, Pageable pageable);
    
    /**
     * Find tickets assigned to a specific user
     * 
     * @param assignedTo The user ID
     * @param pageable Pagination information
     * @return Page of tickets
     */
    Page<Ticket> findByAssignedTo(Long assignedTo, Pageable pageable);
    
    /**
     * Find tickets by status
     * 
     * @param status The ticket status
     * @param pageable Pagination information
     * @return Page of tickets
     */
    Page<Ticket> findByStatus(TicketStatus status, Pageable pageable);
    
    /**
     * Find tickets by priority
     * 
     * @param priority The ticket priority
     * @param pageable Pagination information
     * @return Page of tickets
     */
    Page<Ticket> findByPriority(TicketPriority priority, Pageable pageable);
    
    /**
     * Find tickets by category
     * 
     * @param category The ticket category
     * @param pageable Pagination information
     * @return Page of tickets
     */
    Page<Ticket> findByCategory(TicketCategory category, Pageable pageable);
    
    /**
     * Find tickets by department
     * 
     * @param departmentId The department ID
     * @param pageable Pagination information
     * @return Page of tickets
     */
    Page<Ticket> findByDepartmentId(Long departmentId, Pageable pageable);
    
    /**
     * Find tickets created by user with specific status
     * 
     * @param createdBy The user ID
     * @param status The ticket status
     * @param pageable Pagination information
     * @return Page of tickets
     */
    Page<Ticket> findByCreatedByAndStatus(Long createdBy, TicketStatus status, Pageable pageable);
    
    /**
     * Find tickets assigned to user with specific status
     * 
     * @param assignedTo The user ID
     * @param status The ticket status
     * @param pageable Pagination information
     * @return Page of tickets
     */
    Page<Ticket> findByAssignedToAndStatus(Long assignedTo, TicketStatus status, Pageable pageable);
    
    /**
     * Find active tickets (OPEN, IN_PROGRESS, ON_HOLD)
     * 
     * @param pageable Pagination information
     * @return Page of active tickets
     */
    @Query("SELECT t FROM Ticket t WHERE t.status IN ('OPEN', 'IN_PROGRESS', 'ON_HOLD')")
    Page<Ticket> findActiveTickets(Pageable pageable);
    
    /**
     * Find active tickets created by a user
     * 
     * @param createdBy The user ID
     * @param pageable Pagination information
     * @return Page of active tickets
     */
    @Query("SELECT t FROM Ticket t WHERE t.createdBy = :createdBy AND t.status IN ('OPEN', 'IN_PROGRESS', 'ON_HOLD')")
    Page<Ticket> findActiveTicketsByUser(@Param("createdBy") Long createdBy, Pageable pageable);
    
    /**
     * Find active tickets assigned to a user
     * 
     * @param assignedTo The user ID
     * @param pageable Pagination information
     * @return Page of active tickets
     */
    @Query("SELECT t FROM Ticket t WHERE t.assignedTo = :assignedTo AND t.status IN ('OPEN', 'IN_PROGRESS', 'ON_HOLD')")
    Page<Ticket> findActiveTicketsAssignedToUser(@Param("assignedTo") Long assignedTo, Pageable pageable);
    
    /**
     * Find overdue tickets
     * 
     * @param currentTime Current timestamp
     * @param pageable Pagination information
     * @return Page of overdue tickets
     */
    @Query("SELECT t FROM Ticket t WHERE t.dueDate < :currentTime AND t.status IN ('OPEN', 'IN_PROGRESS', 'ON_HOLD')")
    Page<Ticket> findOverdueTickets(@Param("currentTime") LocalDateTime currentTime, Pageable pageable);
    
    /**
     * Find high priority tickets
     * 
     * @param pageable Pagination information
     * @return Page of high priority tickets
     */
    @Query("SELECT t FROM Ticket t WHERE t.priority IN ('HIGH', 'CRITICAL') AND t.status IN ('OPEN', 'IN_PROGRESS', 'ON_HOLD')")
    Page<Ticket> findHighPriorityTickets(Pageable pageable);
    
    /**
     * Find flagged tickets
     * 
     * @param pageable Pagination information
     * @return Page of flagged tickets
     */
    Page<Ticket> findByIsFlaggedTrue(Pageable pageable);
    
    /**
     * Find unassigned tickets
     * 
     * @param pageable Pagination information
     * @return Page of unassigned tickets
     */
    @Query("SELECT t FROM Ticket t WHERE t.assignedTo IS NULL AND t.status IN ('OPEN', 'IN_PROGRESS')")
    Page<Ticket> findUnassignedTickets(Pageable pageable);
    
    /**
     * Search tickets by title or description
     * 
     * @param searchTerm The search term
     * @param pageable Pagination information
     * @return Page of matching tickets
     */
    @Query("SELECT t FROM Ticket t WHERE LOWER(t.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(t.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Ticket> searchTickets(@Param("searchTerm") String searchTerm, Pageable pageable);
    
    /**
     * Count tickets by status for a user
     * 
     * @param createdBy The user ID
     * @return List of ticket counts by status
     */
    @Query("SELECT t.status, COUNT(t) FROM Ticket t WHERE t.createdBy = :createdBy GROUP BY t.status")
    List<Object[]> countTicketsByStatusForUser(@Param("createdBy") Long createdBy);
    
    /**
     * Count tickets by priority for a user
     * 
     * @param createdBy The user ID
     * @return List of ticket counts by priority
     */
    @Query("SELECT t.priority, COUNT(t) FROM Ticket t WHERE t.createdBy = :createdBy GROUP BY t.priority")
    List<Object[]> countTicketsByPriorityForUser(@Param("createdBy") Long createdBy);
    
    /**
     * Count tickets by category for a user
     * 
     * @param createdBy The user ID
     * @return List of ticket counts by category
     */
    @Query("SELECT t.category, COUNT(t) FROM Ticket t WHERE t.createdBy = :createdBy GROUP BY t.category")
    List<Object[]> countTicketsByCategoryForUser(@Param("createdBy") Long createdBy);
    
    /**
     * Get average resolution time for a user's tickets
     * 
     * @param createdBy The user ID
     * @return Average resolution time in hours
     */
    @Query(value = "SELECT AVG(EXTRACT(EPOCH FROM (resolved_at - created_at))/3600) FROM tickets " +
           "WHERE created_by = :createdBy AND resolved_at IS NOT NULL", nativeQuery = true)
    Double getAverageResolutionTimeForUser(@Param("createdBy") Long createdBy);
    
    /**
     * Count total tickets for a user
     * 
     * @param createdBy The user ID
     * @return Total ticket count
     */
    long countByCreatedBy(Long createdBy);
    
    /**
     * Count active tickets for a user
     * 
     * @param createdBy The user ID
     * @return Active ticket count
     */
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.createdBy = :createdBy AND t.status IN ('OPEN', 'IN_PROGRESS', 'ON_HOLD')")
    long countActiveTicketsByUser(@Param("createdBy") Long createdBy);
    
    /**
     * Count resolved tickets for a user
     * 
     * @param createdBy The user ID
     * @return Resolved ticket count
     */
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.createdBy = :createdBy AND t.status IN ('RESOLVED', 'CLOSED')")
    long countResolvedTicketsByUser(@Param("createdBy") Long createdBy);
    
    /**
     * Find tickets created within a date range
     * 
     * @param startDate Start date
     * @param endDate End date
     * @param pageable Pagination information
     * @return Page of tickets
     */
    @Query("SELECT t FROM Ticket t WHERE t.createdAt BETWEEN :startDate AND :endDate")
    Page<Ticket> findTicketsCreatedBetween(@Param("startDate") LocalDateTime startDate, 
                                          @Param("endDate") LocalDateTime endDate, 
                                          Pageable pageable);
    
    /**
     * Find tickets by multiple criteria
     * 
     * @param createdBy Creator user ID (optional)
     * @param assignedTo Assignee user ID (optional)
     * @param status Ticket status (optional)
     * @param priority Ticket priority (optional)
     * @param category Ticket category (optional)
     * @param departmentId Department ID (optional)
     * @param pageable Pagination information
     * @return Page of matching tickets
     */
    @Query("SELECT t FROM Ticket t WHERE " +
           "(:createdBy IS NULL OR t.createdBy = :createdBy) AND " +
           "(:assignedTo IS NULL OR t.assignedTo = :assignedTo) AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:priority IS NULL OR t.priority = :priority) AND " +
           "(:category IS NULL OR t.category = :category) AND " +
           "(:departmentId IS NULL OR t.departmentId = :departmentId)")
    Page<Ticket> findTicketsByCriteria(@Param("createdBy") Long createdBy,
                                      @Param("assignedTo") Long assignedTo,
                                      @Param("status") TicketStatus status,
                                      @Param("priority") TicketPriority priority,
                                      @Param("category") TicketCategory category,
                                      @Param("departmentId") Long departmentId,
                                      Pageable pageable);
    
    /**
     * Generate a unique ticket number using database sequence
     * 
     * @return Generated ticket number
     */
    @Query(value = "SELECT generate_ticket_number()", nativeQuery = true)
    String generateTicketNumber();
}
