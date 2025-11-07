package com.gvkss.patil.user_service.controller;

import com.gvkss.patil.user_service.dto.*;
import com.gvkss.patil.user_service.service.TeamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for team operations
 * Provides endpoints for team CRUD operations and member management
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@RestController
@RequestMapping("/teams")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Team Management", description = "Team management APIs")
public class TeamController {
    
    private final TeamService teamService;
    
    /**
     * Create a new team
     */
    @PostMapping
    @Operation(summary = "Create team", description = "Create a new team")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or hasRole('DEPARTMENT_HEAD')")
    public ResponseEntity<ApiResponse<TeamResponse>> createTeam(@Valid @RequestBody CreateTeamRequest request) {
        log.info("Creating team: {}", request.getName());
        
        TeamResponse team = teamService.createTeam(request);
        
        return ResponseEntity.ok(ApiResponse.success(team, "Team created successfully"));
    }
    
    /**
     * Get all teams with pagination
     */
    @GetMapping
    @Operation(summary = "Get teams", description = "Get all teams with pagination")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or hasRole('DEPARTMENT_HEAD') or hasRole('TEAM_LEAD') or hasRole('SUPPORT_AGENT')")
    public ResponseEntity<ApiResponse<Page<TeamResponse>>> getTeams(Pageable pageable) {
        log.info("Getting teams with pagination: {}", pageable);
        
        Page<TeamResponse> teams = teamService.getTeams(pageable);
        
        return ResponseEntity.ok(ApiResponse.success(teams, "Teams retrieved successfully"));
    }
    
    /**
     * Get team by ID
     */
    @GetMapping("/{teamId}")
    @Operation(summary = "Get team by ID", description = "Get team details by ID")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or hasRole('DEPARTMENT_HEAD') or hasRole('TEAM_LEAD')")
    public ResponseEntity<ApiResponse<TeamResponse>> getTeam(@PathVariable Long teamId) {
        log.info("Getting team by ID: {}", teamId);
        
        TeamResponse team = teamService.getTeamById(teamId);
        
        return ResponseEntity.ok(ApiResponse.success(team, "Team retrieved successfully"));
    }
    
    /**
     * Update team
     */
    @PutMapping("/{teamId}")
    @Operation(summary = "Update team", description = "Update team information")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or hasRole('DEPARTMENT_HEAD') or hasRole('TEAM_LEAD')")
    public ResponseEntity<ApiResponse<TeamResponse>> updateTeam(
            @PathVariable Long teamId,
            @Valid @RequestBody UpdateTeamRequest request) {
        log.info("Updating team: {}", teamId);
        
        TeamResponse team = teamService.updateTeam(teamId, request);
        
        return ResponseEntity.ok(ApiResponse.success(team, "Team updated successfully"));
    }
    
    /**
     * Delete team
     */
    @DeleteMapping("/{teamId}")
    @Operation(summary = "Delete team", description = "Delete a team")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteTeam(@PathVariable Long teamId) {
        log.info("Deleting team: {}", teamId);
        
        teamService.deleteTeam(teamId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Team deleted successfully"));
    }
    
    /**
     * Get teams by department
     */
    @GetMapping("/department/{departmentId}")
    @Operation(summary = "Get teams by department", description = "Get all teams in a department")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or hasRole('DEPARTMENT_HEAD') or hasRole('TEAM_LEAD')")
    public ResponseEntity<ApiResponse<List<TeamResponse>>> getTeamsByDepartment(@PathVariable Long departmentId) {
        log.info("Getting teams by department: {}", departmentId);
        
        List<TeamResponse> teams = teamService.getTeamsByDepartment(departmentId);
        
        return ResponseEntity.ok(ApiResponse.success(teams, "Teams retrieved successfully"));
    }
    
    /**
     * Add member to team
     */
    @PostMapping("/{teamId}/members")
    @Operation(summary = "Add member to team", description = "Add a user to a team")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or hasRole('DEPARTMENT_HEAD') or hasRole('TEAM_LEAD')")
    public ResponseEntity<ApiResponse<TeamMemberResponse>> addMember(
            @PathVariable Long teamId,
            @Valid @RequestBody AddMemberRequest request) {
        log.info("Adding member to team: {} - user: {}", teamId, request.getUserId());
        
        TeamMemberResponse member = teamService.addMemberToTeam(teamId, request);
        
        return ResponseEntity.ok(ApiResponse.success(member, "Member added to team successfully"));
    }
    
    /**
     * Remove member from team
     */
    @DeleteMapping("/{teamId}/members/{userId}")
    @Operation(summary = "Remove member from team", description = "Remove a user from a team")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or hasRole('DEPARTMENT_HEAD') or hasRole('TEAM_LEAD')")
    public ResponseEntity<ApiResponse<Void>> removeMember(
            @PathVariable Long teamId,
            @PathVariable Long userId) {
        log.info("Removing member from team: {} - user: {}", teamId, userId);
        
        teamService.removeMemberFromTeam(teamId, userId);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Member removed from team successfully"));
    }
    
    /**
     * Get team members
     */
    @GetMapping("/{teamId}/members")
    @Operation(summary = "Get team members", description = "Get all members of a team")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or hasRole('DEPARTMENT_HEAD') or hasRole('TEAM_LEAD') or hasRole('SUPPORT_AGENT')")
    public ResponseEntity<ApiResponse<List<TeamMemberResponse>>> getTeamMembers(@PathVariable Long teamId) {
        log.info("Getting members for team: {}", teamId);
        
        List<TeamMemberResponse> members = teamService.getTeamMembers(teamId);
        
        return ResponseEntity.ok(ApiResponse.success(members, "Team members retrieved successfully"));
    }
    
    /**
     * Search teams by name
     */
    @GetMapping("/search")
    @Operation(summary = "Search teams", description = "Search teams by name")
    @PreAuthorize("hasRole('SYSTEM_ADMIN') or hasRole('DEPARTMENT_HEAD') or hasRole('TEAM_LEAD')")
    public ResponseEntity<ApiResponse<Page<TeamResponse>>> searchTeams(
            @RequestParam String searchTerm,
            Pageable pageable) {
        log.info("Searching teams with term: {}", searchTerm);
        
        Page<TeamResponse> teams = teamService.searchTeams(searchTerm, pageable);
        
        return ResponseEntity.ok(ApiResponse.success(teams, "Teams search completed successfully"));
    }
}
