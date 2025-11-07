package com.gvkss.patil.ticket_service.controller;

import com.gvkss.patil.ticket_service.dto.ApiResponse;
import com.gvkss.patil.ticket_service.dto.CommentRequest;
import com.gvkss.patil.ticket_service.dto.CommentResponse;
import com.gvkss.patil.ticket_service.dto.TicketRequest;
import com.gvkss.patil.ticket_service.dto.TicketResponse;
import com.gvkss.patil.ticket_service.dto.TicketUpdateRequest;
import com.gvkss.patil.ticket_service.dto.TicketStatsResponse;
import com.gvkss.patil.ticket_service.enums.TicketCategory;
import com.gvkss.patil.ticket_service.security.UserPrincipal;
import com.gvkss.patil.ticket_service.service.CommentService;
import com.gvkss.patil.ticket_service.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for ticket operations.
 * Provides endpoints for ticket CRUD operations, statistics, and management.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Ticket Management", description = "Ticket management APIs")
public class TicketController {
    
    private final TicketService ticketService;
    private final CommentService commentService;
    
    /**
     * Helper method to safely extract UserPrincipal from Authentication
     */
    private UserPrincipal getCurrentUser(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            log.warn("No authentication found in request");
            throw new RuntimeException("Authentication required");
        }
        return (UserPrincipal) authentication.getPrincipal();
    }
    
    /**
     * Create a new ticket
     * 
     * @param request Ticket creation request
     * @param authentication Current user authentication
     * @return Created ticket response
     */
    @PostMapping
    @Operation(summary = "Create ticket", description = "Create a new support ticket")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Ticket created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ApiResponse<TicketResponse>> createTicket(
            @Valid @RequestBody TicketRequest request,
            Authentication authentication) {
        
        UserPrincipal user = getCurrentUser(authentication);
        log.info("Creating ticket for user: {}", user.getEmail());
        
        TicketResponse ticket = ticketService.createTicket(request, user.getId());
        
        return ResponseEntity.status(201)
                .body(ApiResponse.created(ticket, "Ticket created successfully"));
    }
    
    /**
     * Get ticket by ID
     * 
     * @param ticketId Ticket ID
     * @param authentication Current user authentication
     * @return Ticket response
     */
    @GetMapping("/{ticketId}")
    @Operation(summary = "Get ticket by ID", description = "Retrieve a ticket by its ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Ticket retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Ticket not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<ApiResponse<?>> getTicketById(
            @PathVariable Long ticketId,
            Authentication authentication) {
        
        UserPrincipal user = getCurrentUser(authentication);
        log.debug("Getting ticket {} for user: {}", ticketId, user.getEmail());
        
        TicketResponse ticket = ticketService.getTicketById(ticketId);
        
        // Check access permissions (users can only see their own tickets unless they're staff)
        if (!user.isAdmin() && !user.isManager() && !user.isSupportAgent() && 
            !ticket.getCreatedBy().equals(user.getId()) && 
            !user.getId().equals(ticket.getAssignedTo())) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.forbidden("Access denied to this ticket"));
        }
        
        return ResponseEntity.ok(ApiResponse.success(ticket, "Ticket retrieved successfully"));
    }
    
    /**
     * Update an existing ticket
     * 
     * @param ticketId Ticket ID
     * @param request Ticket update request
     * @param authentication Current user authentication
     * @return Updated ticket response
     */
    @PutMapping("/{ticketId}")
    @Operation(summary = "Update ticket", description = "Update an existing ticket")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Ticket updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Ticket not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<ApiResponse<?>> updateTicket(
            @PathVariable Long ticketId,
            @Valid @RequestBody TicketUpdateRequest request,
            Authentication authentication) {
        
        UserPrincipal user = getCurrentUser(authentication);
        log.info("Updating ticket {} by user: {}", ticketId, user.getEmail());
        
        // Get existing ticket to check permissions
        TicketResponse existingTicket = ticketService.getTicketById(ticketId);
        
        // Check update permissions
        boolean canUpdate = user.isAdmin() || user.isManager() || user.isSupportAgent() ||
                           existingTicket.getCreatedBy().equals(user.getId()) ||
                           user.getId().equals(existingTicket.getAssignedTo());
        
        if (!canUpdate) {
            return ResponseEntity.status(403)
                    .body(ApiResponse.forbidden("Access denied to update this ticket"));
        }
        
        // Restrict what end users can update
        if (user.isEndUser() && existingTicket.getCreatedBy().equals(user.getId())) {
            // End users can only update certain fields on their own tickets
            if (request.getStatus() != null || request.getAssignedTo() != null) {
                return ResponseEntity.status(403)
                        .body(ApiResponse.forbidden("End users cannot change ticket status or assignment"));
            }
        }
        
        TicketResponse updatedTicket = ticketService.updateTicket(ticketId, request, user.getId());
        
        return ResponseEntity.ok(ApiResponse.success(updatedTicket, "Ticket updated successfully"));
    }
    
    /**
     * Delete a ticket (soft delete)
     * 
     * @param ticketId Ticket ID
     * @param authentication Current user authentication
     * @return Success response
     */
    @DeleteMapping("/{ticketId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or hasRole('DEPARTMENT_HEAD')")
    @Operation(summary = "Delete ticket", description = "Delete a ticket (admin only)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Ticket deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Ticket not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<ApiResponse<Void>> deleteTicket(
            @PathVariable Long ticketId,
            Authentication authentication) {
        
        UserPrincipal user = getCurrentUser(authentication);
        log.info("Deleting ticket {} by user: {}", ticketId, user.getEmail());
        
        ticketService.deleteTicket(ticketId, user.getId());
        
        return ResponseEntity.ok(ApiResponse.success("Ticket deleted successfully"));
    }
    
    /**
     * Get all tickets with pagination and filtering
     * 
     * @param page Page number (0-based)
     * @param size Page size
     * @param sortBy Sort field
     * @param sortDir Sort direction (asc, desc)
     * @param authentication Current user authentication
     * @return Page of tickets
     */
    @GetMapping
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or hasRole('DEPARTMENT_HEAD') or hasRole('TEAM_LEAD') or hasRole('SUPPORT_AGENT')")
    @Operation(summary = "Get all tickets", description = "Get all tickets with pagination (staff only)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tickets retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<ApiResponse<Page<TicketResponse>>> getAllTickets(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "desc") String sortDir,
            Authentication authentication) {
        
        UserPrincipal user = getCurrentUser(authentication);
        log.debug("Getting all tickets for user: {}", user.getEmail());
        
        Page<TicketResponse> tickets = ticketService.getAllTickets(page, size, sortBy, sortDir);
        
        // Create pagination metadata
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("page", tickets.getNumber());
        metadata.put("size", tickets.getSize());
        metadata.put("totalElements", tickets.getTotalElements());
        metadata.put("totalPages", tickets.getTotalPages());
        metadata.put("isFirst", tickets.isFirst());
        metadata.put("isLast", tickets.isLast());
        
        return ResponseEntity.ok(ApiResponse.success(tickets, "Tickets retrieved successfully", metadata));
    }
    
    /**
     * Get tickets created by the current user
     * 
     * @param page Page number (0-based)
     * @param size Page size
     * @param sortBy Sort field
     * @param sortDir Sort direction (asc, desc)
     * @param authentication Current user authentication
     * @return Page of user's tickets
     */
    @GetMapping("/my-tickets")
    @Operation(summary = "Get my tickets", description = "Get tickets created by the current user")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User tickets retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ApiResponse<Page<TicketResponse>>> getMyTickets(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "desc") String sortDir,
            Authentication authentication) {
        
        UserPrincipal user = getCurrentUser(authentication);
        log.debug("Getting tickets for user: {}", user.getEmail());
        
        Page<TicketResponse> tickets = ticketService.getUserTickets(user.getId(), page, size, sortBy, sortDir);
        
        // Create pagination metadata
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("page", tickets.getNumber());
        metadata.put("size", tickets.getSize());
        metadata.put("totalElements", tickets.getTotalElements());
        metadata.put("totalPages", tickets.getTotalPages());
        metadata.put("isFirst", tickets.isFirst());
        metadata.put("isLast", tickets.isLast());
        
        return ResponseEntity.ok(ApiResponse.success(tickets, "User tickets retrieved successfully", metadata));
    }
    
    /**
     * Get tickets created by a specific user
     * 
     * @param userId User ID
     * @param page Page number (0-based)
     * @param size Page size
     * @param sortBy Sort field
     * @param sortDir Sort direction (asc, desc)
     * @param authentication Current user authentication
     * @return Page of user's tickets
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or hasRole('DEPARTMENT_HEAD') or hasRole('TEAM_LEAD') or hasRole('SUPPORT_AGENT')")
    @Operation(summary = "Get user tickets", description = "Get tickets created by a specific user (staff only)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User tickets retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<ApiResponse<Page<TicketResponse>>> getUserTickets(
            @PathVariable Long userId,
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort field") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "desc") String sortDir,
            Authentication authentication) {
        
        UserPrincipal user = getCurrentUser(authentication);
        log.debug("Getting tickets for user: {} by: {}", userId, user.getEmail());
        
        Page<TicketResponse> tickets = ticketService.getUserTickets(userId, page, size, sortBy, sortDir);
        
        // Create pagination metadata
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("page", tickets.getNumber());
        metadata.put("size", tickets.getSize());
        metadata.put("totalElements", tickets.getTotalElements());
        metadata.put("totalPages", tickets.getTotalPages());
        metadata.put("isFirst", tickets.isFirst());
        metadata.put("isLast", tickets.isLast());
        
        return ResponseEntity.ok(ApiResponse.success(tickets, "User tickets retrieved successfully", metadata));
    }
    
    /**
     * Get ticket statistics for the current user
     * 
     * @param authentication Current user authentication
     * @return User ticket statistics
     */
    @GetMapping("/stats/my-stats")
    @Operation(summary = "Get my ticket statistics", description = "Get ticket statistics for the current user")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User statistics retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ApiResponse<TicketStatsResponse>> getMyTicketStats(
            Authentication authentication) {
        
        UserPrincipal user = getCurrentUser(authentication);
        log.debug("Getting ticket stats for user: {}", user.getEmail());
        
        TicketStatsResponse stats = ticketService.getUserTicketStats(user.getId());
        
        return ResponseEntity.ok(ApiResponse.success(stats, "User ticket statistics retrieved successfully"));
    }
    
    /**
     * Get ticket statistics for a specific user
     * 
     * @param userId User ID
     * @param authentication Current user authentication
     * @return User ticket statistics
     */
    @GetMapping("/stats/user/{userId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or hasRole('DEPARTMENT_HEAD') or hasRole('TEAM_LEAD') or hasRole('SUPPORT_AGENT')")
    @Operation(summary = "Get user ticket statistics", description = "Get ticket statistics for a specific user (staff only)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User statistics retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<ApiResponse<TicketStatsResponse>> getUserTicketStats(
            @PathVariable Long userId,
            Authentication authentication) {
        
        UserPrincipal user = getCurrentUser(authentication);
        log.debug("Getting ticket stats for user: {} by: {}", userId, user.getEmail());
        
        TicketStatsResponse stats = ticketService.getUserTicketStats(userId);
        
        return ResponseEntity.ok(ApiResponse.success(stats, "User ticket statistics retrieved successfully"));
    }
    
    /**
     * Get available ticket categories
     * 
     * @return List of ticket categories
     */
    @GetMapping("/categories")
    @Operation(summary = "Get ticket categories", description = "Get all available ticket categories")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Categories retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ApiResponse<List<TicketCategory>>> getTicketCategories() {
        
        log.debug("Getting ticket categories");
        
        List<TicketCategory> categories = ticketService.getTicketCategories();
        
        return ResponseEntity.ok(ApiResponse.success(categories, "Ticket categories retrieved successfully"));
    }
    
    /**
     * Escalate a ticket
     * 
     * @param ticketId Ticket ID
     * @param authentication Current user authentication
     * @return Updated ticket response
     */
    @PostMapping("/{ticketId}/escalate")
    @PreAuthorize("hasRole('SUPPORT_AGENT') or hasRole('TEAM_LEAD') or hasRole('DEPARTMENT_HEAD') or hasRole('SYSTEM_ADMIN')")
    @Operation(summary = "Escalate ticket", description = "Escalate a ticket to higher priority (staff only)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Ticket escalated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Ticket not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<ApiResponse<TicketResponse>> escalateTicket(
            @PathVariable Long ticketId,
            Authentication authentication) {
        
        UserPrincipal user = getCurrentUser(authentication);
        log.info("Escalating ticket {} by user: {}", ticketId, user.getEmail());
        
        TicketResponse escalatedTicket = ticketService.escalateTicket(ticketId, user.getId());
        
        return ResponseEntity.ok(ApiResponse.success(escalatedTicket, "Ticket escalated successfully"));
    }
    
    // ============================================================================
    // COMMENT MANAGEMENT ENDPOINTS
    // ============================================================================
    
    /**
     * Add comment to ticket
     * 
     * @param ticketId Ticket ID
     * @param request Comment request
     * @param authentication Current user authentication
     * @return Created comment response
     */
    @PostMapping("/{ticketId}/comments")
    @Operation(summary = "Add comment to ticket", description = "Add a comment or internal note to a ticket")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Comment created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Ticket not found")
    })
    public ResponseEntity<ApiResponse<CommentResponse>> addComment(
            @PathVariable Long ticketId,
            @Valid @RequestBody CommentRequest request,
            Authentication authentication) {
        
        UserPrincipal user = getCurrentUser(authentication);
        log.info("Adding comment to ticket: {} by user: {}", ticketId, user.getEmail());
        
        // Extract name from email (before @) or use email
        String userName = user.getEmail().split("@")[0];
        
        CommentResponse comment = commentService.addComment(
            ticketId, 
            request, 
            user.getId(), 
            userName,
            user.getEmail()
        );
        
        return ResponseEntity.status(201)
                .body(ApiResponse.created(comment, "Comment added successfully"));
    }
    
    /**
     * Get ticket comments
     * 
     * @param ticketId Ticket ID
     * @param includeInternal Whether to include internal notes
     * @param authentication Current user authentication
     * @return List of comments
     */
    @GetMapping("/{ticketId}/comments")
    @Operation(summary = "Get ticket comments", description = "Get all comments for a ticket")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Comments retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Ticket not found")
    })
    public ResponseEntity<ApiResponse<List<CommentResponse>>> getTicketComments(
            @PathVariable Long ticketId,
            @Parameter(description = "Include internal notes (staff only)") 
            @RequestParam(defaultValue = "false") boolean includeInternal,
            Authentication authentication) {
        
        UserPrincipal user = getCurrentUser(authentication);
        log.debug("Getting comments for ticket: {} by user: {}", ticketId, user.getEmail());
        
        // Only staff can see internal comments
        boolean showInternal = includeInternal && (user.isAdmin() || user.isManager() || user.isSupportAgent());
        
        List<CommentResponse> comments = commentService.getTicketComments(ticketId, showInternal);
        
        return ResponseEntity.ok(ApiResponse.success(comments, "Comments retrieved successfully"));
    }
    
    /**
     * Update a comment
     * 
     * @param commentId Comment ID
     * @param request Comment update request
     * @param authentication Current user authentication
     * @return Updated comment
     */
    @PutMapping("/comments/{commentId}")
    @Operation(summary = "Update comment", description = "Update a comment (creator only)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Comment updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Comment not found")
    })
    public ResponseEntity<ApiResponse<CommentResponse>> updateComment(
            @PathVariable Long commentId,
            @Valid @RequestBody CommentRequest request,
            Authentication authentication) {
        
        UserPrincipal user = getCurrentUser(authentication);
        log.info("Updating comment: {} by user: {}", commentId, user.getEmail());
        
        CommentResponse comment = commentService.updateComment(commentId, request, user.getId());
        
        return ResponseEntity.ok(ApiResponse.success(comment, "Comment updated successfully"));
    }
    
    /**
     * Delete a comment
     * 
     * @param commentId Comment ID
     * @param authentication Current user authentication
     * @return Success response
     */
    @DeleteMapping("/comments/{commentId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or hasRole('DEPARTMENT_HEAD')")
    @Operation(summary = "Delete comment", description = "Delete a comment (admin only)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Comment deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Access denied"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Comment not found")
    })
    public ResponseEntity<ApiResponse<Void>> deleteComment(
            @PathVariable Long commentId,
            Authentication authentication) {
        
        UserPrincipal user = getCurrentUser(authentication);
        log.info("Deleting comment: {} by user: {}", commentId, user.getEmail());
        
        commentService.deleteComment(commentId, user.getId());
        
        return ResponseEntity.ok(ApiResponse.success("Comment deleted successfully"));
    }
    
    /**
     * Get comment count for a ticket
     * 
     * @param ticketId Ticket ID
     * @param includeInternal Whether to include internal notes
     * @param authentication Current user authentication
     * @return Comment count
     */
    @GetMapping("/{ticketId}/comments/count")
    @Operation(summary = "Get comment count", description = "Get number of comments for a ticket")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Comment count retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ApiResponse<Long>> getCommentCount(
            @PathVariable Long ticketId,
            @Parameter(description = "Include internal notes (staff only)")
            @RequestParam(defaultValue = "false") boolean includeInternal,
            Authentication authentication) {
        
        UserPrincipal user = getCurrentUser(authentication);
        log.debug("Getting comment count for ticket: {}", ticketId);
        
        boolean showInternal = includeInternal && (user.isAdmin() || user.isManager() || user.isSupportAgent());
        
        Long count = commentService.getCommentCount(ticketId, showInternal);
        
        return ResponseEntity.ok(ApiResponse.success(count, "Comment count retrieved successfully"));
    }
}
