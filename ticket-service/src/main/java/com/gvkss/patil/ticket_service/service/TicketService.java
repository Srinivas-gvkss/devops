package com.gvkss.patil.ticket_service.service;

import com.gvkss.patil.ticket_service.dto.TicketRequest;
import com.gvkss.patil.ticket_service.dto.TicketResponse;
import com.gvkss.patil.ticket_service.dto.TicketUpdateRequest;
import com.gvkss.patil.ticket_service.dto.TicketStatsResponse;
import com.gvkss.patil.ticket_service.entity.Ticket;
import com.gvkss.patil.ticket_service.enums.TicketCategory;
import com.gvkss.patil.ticket_service.enums.TicketPriority;
import com.gvkss.patil.ticket_service.enums.TicketStatus;
import com.gvkss.patil.ticket_service.exception.TicketNotFoundException;
import com.gvkss.patil.ticket_service.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service class for ticket operations.
 * Handles business logic for ticket management, including CRUD operations,
 * statistics calculation, and business rule enforcement.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TicketService {
    
    private final TicketRepository ticketRepository;
    private final TicketRoutingService ticketRoutingService;
    
    // Removed static sequence - using database sequence instead
    
    /**
     * Create a new ticket
     * 
     * @param request The ticket creation request
     * @param createdBy The ID of the user creating the ticket
     * @return Created ticket response
     */
    public TicketResponse createTicket(TicketRequest request, Long createdBy) {
        log.info("Creating ticket for user: {}", createdBy);
        log.info("Ticket request - departmentId: {}, category: {}", request.getDepartmentId(), request.getCategory());
        
        // Validate request
        request.validateForCreation();
        
        // Auto-assign department if not provided, based on category
        Long departmentId = request.getDepartmentId();
        if (departmentId == null && request.getCategory() != null) {
            String departmentCode = ticketRoutingService.getDepartmentCodeForCategory(request.getCategory());
            log.info("Auto-assigning department based on category: {} -> {}", request.getCategory(), departmentCode);
            // Note: In a real implementation, you would query the department service to get the ID
            // For now, the frontend will send the department ID based on this code
        }
        
        // Build ticket entity
        Ticket ticket = Ticket.builder()
                .ticketNumber(generateTicketNumber())
                .title(request.getTitle().trim())
                .description(request.getDescription().trim())
                .priority(request.getPriorityOrDefault())
                .category(request.getCategory())
                .createdBy(createdBy)
                .departmentId(departmentId)
                .notes(request.getNotes())
                .source(request.getSourceOrDefault())
                .status(TicketStatus.OPEN)
                .isFlagged(false)
                .escalationCount(0)
                // New fields from mockup
                .subCategory(request.getSubCategory())
                .userName(request.getUserName())
                .employeeId(request.getEmployeeId())
                .position(request.getPosition())
                .plantLocation(request.getPlantLocation())
                .build();
        
        // Set due date based on priority and category
        ticket.setDueDate(calculateDueDate(ticket.getPriority(), ticket.getCategory()));
        
        // Validate department assignment
        if (departmentId == null) {
            log.warn("Ticket created without department assignment for category: {}", request.getCategory());
        }
        
        // Save ticket
        Ticket savedTicket = ticketRepository.save(ticket);
        
        log.info("Ticket created successfully: {} for user: {}", savedTicket.getTicketNumber(), createdBy);
        
        return convertToResponse(savedTicket);
    }
    
    /**
     * Get ticket by ID
     * 
     * @param ticketId The ticket ID
     * @return Ticket response
     * @throws TicketNotFoundException if ticket not found
     */
    @Transactional(readOnly = true)
    public TicketResponse getTicketById(Long ticketId) {
        log.debug("Fetching ticket by ID: {}", ticketId);
        
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException("Ticket not found with ID: " + ticketId));
        
        return convertToResponse(ticket);
    }
    
    /**
     * Get ticket by ticket number
     * 
     * @param ticketNumber The ticket number
     * @return Ticket response
     * @throws TicketNotFoundException if ticket not found
     */
    @Transactional(readOnly = true)
    public TicketResponse getTicketByNumber(String ticketNumber) {
        log.debug("Fetching ticket by number: {}", ticketNumber);
        
        Ticket ticket = ticketRepository.findByTicketNumber(ticketNumber)
                .orElseThrow(() -> new TicketNotFoundException("Ticket not found with number: " + ticketNumber));
        
        return convertToResponse(ticket);
    }
    
    /**
     * Update an existing ticket
     * 
     * @param ticketId The ticket ID
     * @param request The update request
     * @param updatedBy The ID of the user updating the ticket
     * @return Updated ticket response
     * @throws TicketNotFoundException if ticket not found
     */
    public TicketResponse updateTicket(Long ticketId, TicketRequest request, Long updatedBy) {
        log.info("Updating ticket: {} by user: {}", ticketId, updatedBy);
        
        // Validate request
        request.validateForUpdate();
        
        // Fetch existing ticket
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException("Ticket not found with ID: " + ticketId));
        
        // Update fields if provided
        if (request.getTitle() != null && !request.getTitle().trim().isEmpty()) {
            ticket.setTitle(request.getTitle().trim());
        }
        
        if (request.getDescription() != null && !request.getDescription().trim().isEmpty()) {
            ticket.setDescription(request.getDescription().trim());
        }
        
        if (request.getPriority() != null) {
            ticket.setPriority(request.getPriority());
            // Recalculate due date if priority changed
            ticket.setDueDate(calculateDueDate(ticket.getPriority(), ticket.getCategory()));
        }
        
        if (request.getStatus() != null) {
            ticket.updateStatus(request.getStatus(), updatedBy);
        }
        
        if (request.getAssignedTo() != null) {
            ticket.assignTo(request.getAssignedTo(), updatedBy);
        }
        
        if (request.getDepartmentId() != null) {
            ticket.setDepartmentId(request.getDepartmentId());
        }
        
        if (request.getNotes() != null) {
            ticket.setNotes(request.getNotes());
        }
        
        if (request.getIsFlagged() != null) {
            ticket.setIsFlagged(request.getIsFlagged());
        }
        
        if (request.getSatisfactionRating() != null) {
            ticket.setSatisfactionRating(request.getSatisfactionRating());
        }
        
        if (request.getCustomerFeedback() != null) {
            ticket.setCustomerFeedback(request.getCustomerFeedback());
        }
        
        ticket.setUpdatedBy(updatedBy);
        
        // Save updated ticket
        Ticket savedTicket = ticketRepository.save(ticket);
        
        log.info("Ticket updated successfully: {}", savedTicket.getTicketNumber());
        
        return convertToResponse(savedTicket);
    }
    
    /**
     * Update an existing ticket using TicketUpdateRequest (for partial updates)
     * 
     * @param ticketId The ticket ID
     * @param request The update request
     * @param updatedBy The ID of the user updating the ticket
     * @return Updated ticket response
     * @throws TicketNotFoundException if ticket not found
     */
    public TicketResponse updateTicket(Long ticketId, TicketUpdateRequest request, Long updatedBy) {
        log.info("Updating ticket: {} by user: {}", ticketId, updatedBy);
        
        // Fetch existing ticket
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException("Ticket not found with ID: " + ticketId));
        
        // Update fields if provided (all fields are optional in TicketUpdateRequest)
        if (request.getTitle() != null && !request.getTitle().trim().isEmpty()) {
            ticket.setTitle(request.getTitle().trim());
        }
        
        if (request.getDescription() != null && !request.getDescription().trim().isEmpty()) {
            ticket.setDescription(request.getDescription().trim());
        }
        
        if (request.getPriority() != null) {
            ticket.setPriority(request.getPriority());
            // Recalculate due date if priority changed
            ticket.setDueDate(calculateDueDate(ticket.getPriority(), ticket.getCategory()));
        }
        
        if (request.getCategory() != null) {
            ticket.setCategory(request.getCategory());
            // Recalculate due date if category changed
            ticket.setDueDate(calculateDueDate(ticket.getPriority(), ticket.getCategory()));
        }
        
        if (request.getStatus() != null) {
            ticket.updateStatus(request.getStatus(), updatedBy);
        }
        
        if (request.getAssignedTo() != null) {
            ticket.assignTo(request.getAssignedTo(), updatedBy);
        }
        
        if (request.getDepartmentId() != null) {
            ticket.setDepartmentId(request.getDepartmentId());
        }
        
        if (request.getNotes() != null) {
            ticket.setNotes(request.getNotes());
        }
        
        if (request.getIsFlagged() != null) {
            ticket.setIsFlagged(request.getIsFlagged());
        }
        
        if (request.getSatisfactionRating() != null) {
            ticket.setSatisfactionRating(request.getSatisfactionRating());
        }
        
        if (request.getCustomerFeedback() != null) {
            ticket.setCustomerFeedback(request.getCustomerFeedback());
        }
        
        // Update new fields from mockup
        if (request.getSubCategory() != null) {
            ticket.setSubCategory(request.getSubCategory());
        }
        
        if (request.getUserName() != null) {
            ticket.setUserName(request.getUserName());
        }
        
        if (request.getEmployeeId() != null) {
            ticket.setEmployeeId(request.getEmployeeId());
        }
        
        if (request.getPosition() != null) {
            ticket.setPosition(request.getPosition());
        }
        
        if (request.getPlantLocation() != null) {
            ticket.setPlantLocation(request.getPlantLocation());
        }
        
        if (request.getSource() != null) {
            ticket.setSource(request.getSource());
        }
        
        ticket.setUpdatedBy(updatedBy);
        
        // Save updated ticket
        Ticket savedTicket = ticketRepository.save(ticket);
        
        log.info("Ticket updated successfully: {}", savedTicket.getTicketNumber());
        
        return convertToResponse(savedTicket);
    }
    
    /**
     * Delete a ticket (soft delete by setting status to CANCELLED)
     * 
     * @param ticketId The ticket ID
     * @param deletedBy The ID of the user deleting the ticket
     * @throws TicketNotFoundException if ticket not found
     */
    public void deleteTicket(Long ticketId, Long deletedBy) {
        log.info("Deleting ticket: {} by user: {}", ticketId, deletedBy);
        
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException("Ticket not found with ID: " + ticketId));
        
        // Soft delete by setting status to CANCELLED
        ticket.updateStatus(TicketStatus.CANCELLED, deletedBy);
        ticketRepository.save(ticket);
        
        log.info("Ticket deleted successfully: {}", ticket.getTicketNumber());
    }
    
    /**
     * Get all tickets with pagination and sorting
     * 
     * @param page Page number (0-based)
     * @param size Page size
     * @param sortBy Sort field
     * @param sortDir Sort direction
     * @return Page of tickets
     */
    @Transactional(readOnly = true)
    public Page<TicketResponse> getAllTickets(int page, int size, String sortBy, String sortDir) {
        log.debug("Fetching tickets - page: {}, size: {}, sortBy: {}, sortDir: {}", page, size, sortBy, sortDir);
        
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Ticket> tickets = ticketRepository.findAll(pageable);
        return tickets.map(this::convertToResponse);
    }
    
    /**
     * Get tickets created by a specific user
     * 
     * @param userId The user ID
     * @param page Page number
     * @param size Page size
     * @param sortBy Sort field
     * @param sortDir Sort direction
     * @return Page of user's tickets
     */
    @Transactional(readOnly = true)
    public Page<TicketResponse> getUserTickets(Long userId, int page, int size, String sortBy, String sortDir) {
        log.debug("Fetching tickets for user: {}", userId);
        
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Ticket> tickets = ticketRepository.findByCreatedBy(userId, pageable);
        return tickets.map(this::convertToResponse);
    }
    
    /**
     * Get tickets assigned to a specific user
     * 
     * @param userId The user ID
     * @param page Page number
     * @param size Page size
     * @param sortBy Sort field
     * @param sortDir Sort direction
     * @return Page of assigned tickets
     */
    @Transactional(readOnly = true)
    public Page<TicketResponse> getAssignedTickets(Long userId, int page, int size, String sortBy, String sortDir) {
        log.debug("Fetching assigned tickets for user: {}", userId);
        
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Ticket> tickets = ticketRepository.findByAssignedTo(userId, pageable);
        return tickets.map(this::convertToResponse);
    }
    
    /**
     * Get ticket statistics for a user
     * 
     * @param userId The user ID
     * @return User ticket statistics
     */
    @Transactional(readOnly = true)
    public TicketStatsResponse getUserTicketStats(Long userId) {
        log.debug("Calculating ticket stats for user: {}", userId);
        
        long totalTickets = ticketRepository.countByCreatedBy(userId);
        long activeTickets = ticketRepository.countActiveTicketsByUser(userId);
        long resolvedTickets = ticketRepository.countResolvedTicketsByUser(userId);
        
        // Get status counts
        List<Object[]> statusCounts = ticketRepository.countTicketsByStatusForUser(userId);
        Map<String, Long> statusMap = new HashMap<>();
        for (Object[] row : statusCounts) {
            TicketStatus status = (TicketStatus) row[0];
            Long count = (Long) row[1];
            statusMap.put(status.name(), count);
        }
        
        // Get priority counts
        List<Object[]> priorityCounts = ticketRepository.countTicketsByPriorityForUser(userId);
        Map<String, Long> priorityMap = new HashMap<>();
        for (Object[] row : priorityCounts) {
            TicketPriority priority = (TicketPriority) row[0];
            Long count = (Long) row[1];
            priorityMap.put(priority.name(), count);
        }
        
        // Get category counts
        List<Object[]> categoryCounts = ticketRepository.countTicketsByCategoryForUser(userId);
        Map<String, Long> categoryMap = new HashMap<>();
        for (Object[] row : categoryCounts) {
            TicketCategory category = (TicketCategory) row[0];
            Long count = (Long) row[1];
            categoryMap.put(category.name(), count);
        }
        
        // Get average resolution time
        Double avgResolutionTime = ticketRepository.getAverageResolutionTimeForUser(userId);
        
        return TicketStatsResponse.builder()
                .totalTickets(totalTickets)
                .activeTickets(activeTickets)
                .openTickets(statusMap.getOrDefault("OPEN", 0L))
                .inProgressTickets(statusMap.getOrDefault("IN_PROGRESS", 0L))
                .resolvedTickets(statusMap.getOrDefault("RESOLVED", 0L))
                .closedTickets(statusMap.getOrDefault("CLOSED", 0L))
                .onHoldTickets(statusMap.getOrDefault("ON_HOLD", 0L))
                .cancelledTickets(statusMap.getOrDefault("CANCELLED", 0L))
                .rejectedTickets(statusMap.getOrDefault("REJECTED", 0L))
                .avgResolutionTimeHours(avgResolutionTime)
                .ticketsByStatus(statusMap)
                .ticketsByPriority(priorityMap)
                .ticketsByCategory(categoryMap)
                .build();
    }
    
    /**
     * Get all available ticket categories
     * 
     * @return List of ticket categories
     */
    public List<TicketCategory> getTicketCategories() {
        return List.of(TicketCategory.values());
    }
    
    /**
     * Escalate a ticket
     * 
     * @param ticketId The ticket ID
     * @param escalatedBy The user escalating the ticket
     * @return Updated ticket response
     */
    public TicketResponse escalateTicket(Long ticketId, Long escalatedBy) {
        log.info("Escalating ticket: {} by user: {}", ticketId, escalatedBy);
        
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException("Ticket not found with ID: " + ticketId));
        
        ticket.escalate(escalatedBy);
        Ticket savedTicket = ticketRepository.save(ticket);
        
        log.info("Ticket escalated successfully: {}", savedTicket.getTicketNumber());
        
        return convertToResponse(savedTicket);
    }
    
    /**
     * Convert Ticket entity to TicketResponse DTO
     * 
     * @param ticket The ticket entity
     * @return Ticket response DTO
     */
    private TicketResponse convertToResponse(Ticket ticket) {
        return TicketResponse.builder()
                .id(ticket.getId())
                .ticketNumber(ticket.getTicketNumber())
                .title(ticket.getTitle())
                .description(ticket.getDescription())
                .status(ticket.getStatus())
                .priority(ticket.getPriority())
                .category(ticket.getCategory())
                .createdBy(ticket.getCreatedBy())
                .assignedTo(ticket.getAssignedTo())
                .departmentId(ticket.getDepartmentId())
                .dueDate(ticket.getDueDate())
                .resolvedAt(ticket.getResolvedAt())
                .closedAt(ticket.getClosedAt())
                .resolvedBy(ticket.getResolvedBy())
                .closedBy(ticket.getClosedBy())
                .notes(ticket.getNotes())
                .escalationCount(ticket.getEscalationCount())
                .satisfactionRating(ticket.getSatisfactionRating())
                .customerFeedback(ticket.getCustomerFeedback())
                .isFlagged(ticket.getIsFlagged())
                .source(ticket.getSource())
                // New fields from mockup
                .subCategory(ticket.getSubCategory())
                .userName(ticket.getUserName())
                .employeeId(ticket.getEmployeeId())
                .position(ticket.getPosition())
                .plantLocation(ticket.getPlantLocation())
                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())
                .updatedBy(ticket.getUpdatedBy())
                // Computed fields
                .isActive(ticket.isActive())
                .isOverdue(ticket.isOverdue())
                .ageHours(ticket.getAgeHours())
                .resolutionTimeHours(ticket.getResolutionTimeHours())
                .displaySummary(ticket.getDisplaySummary())
                // Display info
                .statusInfo(TicketResponse.createStatusInfo(ticket.getStatus()))
                .priorityInfo(TicketResponse.createPriorityInfo(ticket.getPriority()))
                .categoryInfo(TicketResponse.createCategoryInfo(ticket.getCategory()))
                .build();
    }
    
    /**
     * Generate a unique ticket number using database sequence
     * 
     * @return Unique ticket number
     */
    private String generateTicketNumber() {
        // Use database function to generate unique ticket number
        String ticketNumber = ticketRepository.generateTicketNumber();
        return ticketNumber;
    }
    
    /**
     * Calculate due date based on priority and category
     * 
     * @param priority Ticket priority
     * @param category Ticket category
     * @return Due date
     */
    private LocalDateTime calculateDueDate(TicketPriority priority, TicketCategory category) {
        int slaHours = Math.min(priority.getSlaHours(), category.getTypicalSlaHours());
        return LocalDateTime.now().plusHours(slaHours);
    }
}
