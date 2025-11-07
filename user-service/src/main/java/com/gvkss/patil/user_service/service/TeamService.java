package com.gvkss.patil.user_service.service;

import com.gvkss.patil.user_service.dto.*;
import com.gvkss.patil.user_service.entity.Department;
import com.gvkss.patil.user_service.entity.Team;
import com.gvkss.patil.user_service.entity.TeamMember;
import com.gvkss.patil.user_service.entity.User;
import com.gvkss.patil.user_service.repository.DepartmentRepository;
import com.gvkss.patil.user_service.repository.TeamMemberRepository;
import com.gvkss.patil.user_service.repository.TeamRepository;
import com.gvkss.patil.user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for team operations
 * Handles business logic for team management including creation, retrieval, update, and deletion
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TeamService {
    
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    
    /**
     * Create a new team
     * 
     * @param request The team creation request
     * @return Created team response
     */
    public TeamResponse createTeam(CreateTeamRequest request) {
        log.info("Creating team: {}", request.getName());
        
        // Validate department exists
        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Department not found with ID: " + request.getDepartmentId()));
        
        // Check if team name already exists in department
        if (teamRepository.existsByNameAndDepartmentIdAndIsActiveTrue(request.getName(), request.getDepartmentId())) {
            throw new RuntimeException("Team name already exists in this department");
        }
        
        // Build team entity
        Team team = Team.builder()
                .name(request.getName())
                .description(request.getDescription())
                .department(department)
                .isActive(request.getIsActive())
                .build();
        
        // Set team lead if provided
        if (request.getTeamLeadId() != null) {
            User teamLead = userRepository.findById(request.getTeamLeadId())
                    .orElseThrow(() -> new RuntimeException("User not found with ID: " + request.getTeamLeadId()));
            team.setTeamLead(teamLead);
        }
        
        // Save team
        Team savedTeam = teamRepository.save(team);
        
        log.info("Team created successfully: {}", savedTeam.getId());
        
        return convertToTeamResponse(savedTeam);
    }
    
    /**
     * Get all teams with pagination
     * 
     * @param pageable Pagination parameters
     * @return Page of team responses
     */
    @Transactional(readOnly = true)
    public Page<TeamResponse> getTeams(Pageable pageable) {
        log.info("Getting teams with pagination: {}", pageable);
        
        Page<Team> teams = teamRepository.findByIsActiveTrue(pageable);
        
        return teams.map(this::convertToTeamResponse);
    }
    
    /**
     * Get team by ID
     * 
     * @param teamId Team ID
     * @return Team response
     */
    @Transactional(readOnly = true)
    public TeamResponse getTeamById(Long teamId) {
        log.info("Getting team by ID: {}", teamId);
        
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found with ID: " + teamId));
        
        return convertToTeamResponse(team);
    }
    
    /**
     * Update team
     * 
     * @param teamId Team ID
     * @param request Update request
     * @return Updated team response
     */
    public TeamResponse updateTeam(Long teamId, UpdateTeamRequest request) {
        log.info("Updating team: {}", teamId);
        
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found with ID: " + teamId));
        
        // Update name if provided
        if (request.getName() != null && !request.getName().trim().isEmpty()) {
            // Check if new name already exists in department
            if (!team.getName().equals(request.getName()) && 
                teamRepository.existsByNameAndDepartmentIdAndIsActiveTrue(request.getName(), team.getDepartment().getId())) {
                throw new RuntimeException("Team name already exists in this department");
            }
            team.setName(request.getName());
        }
        
        // Update description if provided
        if (request.getDescription() != null) {
            team.setDescription(request.getDescription());
        }
        
        // Update department if provided
        if (request.getDepartmentId() != null) {
            Department department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("Department not found with ID: " + request.getDepartmentId()));
            team.setDepartment(department);
        }
        
        // Update team lead if provided
        if (request.getTeamLeadId() != null) {
            User teamLead = userRepository.findById(request.getTeamLeadId())
                    .orElseThrow(() -> new RuntimeException("User not found with ID: " + request.getTeamLeadId()));
            team.setTeamLead(teamLead);
        }
        
        // Update active status if provided
        if (request.getIsActive() != null) {
            team.setIsActive(request.getIsActive());
        }
        
        // Save updated team
        Team updatedTeam = teamRepository.save(team);
        
        log.info("Team updated successfully: {}", updatedTeam.getId());
        
        return convertToTeamResponse(updatedTeam);
    }
    
    /**
     * Delete team
     * 
     * @param teamId Team ID
     */
    public void deleteTeam(Long teamId) {
        log.info("Deleting team: {}", teamId);
        
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found with ID: " + teamId));
        
        // Soft delete by setting isActive to false
        team.setIsActive(false);
        teamRepository.save(team);
        
        log.info("Team deleted successfully: {}", teamId);
    }
    
    /**
     * Get teams by department
     * 
     * @param departmentId Department ID
     * @return List of team responses
     */
    @Transactional(readOnly = true)
    public List<TeamResponse> getTeamsByDepartment(Long departmentId) {
        log.info("Getting teams by department: {}", departmentId);
        
        List<Team> teams = teamRepository.findByDepartmentIdAndIsActiveTrue(departmentId);
        
        return teams.stream()
                .map(this::convertToTeamResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Add member to team
     * 
     * @param teamId Team ID
     * @param request Add member request
     * @return Team member response
     */
    public TeamMemberResponse addMemberToTeam(Long teamId, AddMemberRequest request) {
        log.info("Adding member to team: {} - user: {}", teamId, request.getUserId());
        
        // Validate team exists
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found with ID: " + teamId));
        
        // Validate user exists
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + request.getUserId()));
        
        // Check if user is already a member
        if (teamMemberRepository.existsByTeamIdAndUserIdAndIsActiveTrue(teamId, request.getUserId())) {
            throw new RuntimeException("User is already a member of this team");
        }
        
        // Create team member
        TeamMember teamMember = TeamMember.builder()
                .team(team)
                .user(user)
                .role(request.getRole())
                .isActive(request.getIsActive())
                .build();
        
        // Save team member
        TeamMember savedMember = teamMemberRepository.save(teamMember);
        
        log.info("Member added to team successfully: {}", savedMember.getId());
        
        return convertToTeamMemberResponse(savedMember);
    }
    
    /**
     * Remove member from team
     * 
     * @param teamId Team ID
     * @param userId User ID
     */
    public void removeMemberFromTeam(Long teamId, Long userId) {
        log.info("Removing member from team: {} - user: {}", teamId, userId);
        
        TeamMember teamMember = teamMemberRepository.findByTeamIdAndUserId(teamId, userId)
                .orElseThrow(() -> new RuntimeException("Team membership not found"));
        
        // Soft delete by setting isActive to false
        teamMember.setIsActive(false);
        teamMemberRepository.save(teamMember);
        
        log.info("Member removed from team successfully");
    }
    
    /**
     * Get team members
     * 
     * @param teamId Team ID
     * @return List of team member responses
     */
    @Transactional(readOnly = true)
    public List<TeamMemberResponse> getTeamMembers(Long teamId) {
        log.info("Getting members for team: {}", teamId);
        
        List<TeamMember> members = teamMemberRepository.findByTeamIdWithUserDetails(teamId);
        
        return members.stream()
                .map(this::convertToTeamMemberResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Search teams by name
     * 
     * @param searchTerm Search term
     * @param pageable Pagination parameters
     * @return Page of team responses
     */
    @Transactional(readOnly = true)
    public Page<TeamResponse> searchTeams(String searchTerm, Pageable pageable) {
        log.info("Searching teams with term: {}", searchTerm);
        
        Page<Team> teams = teamRepository.searchByName(searchTerm, pageable);
        
        return teams.map(this::convertToTeamResponse);
    }
    
    /**
     * Convert Team entity to TeamResponse DTO
     * 
     * @param team Team entity
     * @return TeamResponse DTO
     */
    private TeamResponse convertToTeamResponse(Team team) {
        // Get member counts from repository to avoid LAZY loading issues
        int activeMemberCount = (int) teamMemberRepository.countByTeamIdAndIsActiveTrue(team.getId());
        int totalMemberCount = (int) teamMemberRepository.countByTeamId(team.getId());
        
        return TeamResponse.builder()
                .id(team.getId())
                .name(team.getName())
                .description(team.getDescription())
                .departmentId(team.getDepartment().getId())
                .departmentName(team.getDepartment().getName())
                .teamLeadId(team.getTeamLead() != null ? team.getTeamLead().getId() : null)
                .teamLeadName(team.getTeamLead() != null ? team.getTeamLead().getFullName() : null)
                .isActive(team.getIsActive())
                .createdAt(team.getCreatedAt())
                .updatedAt(team.getUpdatedAt())
                .activeMemberCount(activeMemberCount)
                .totalMemberCount(totalMemberCount)
                .build();
    }
    
    /**
     * Convert TeamMember entity to TeamMemberResponse DTO
     * 
     * @param teamMember TeamMember entity
     * @return TeamMemberResponse DTO
     */
    private TeamMemberResponse convertToTeamMemberResponse(TeamMember teamMember) {
        return TeamMemberResponse.builder()
                .id(teamMember.getId())
                .teamId(teamMember.getTeam().getId())
                .teamName(teamMember.getTeam().getName())
                .userId(teamMember.getUser().getId())
                .userName(teamMember.getUser().getFullName())
                .userEmail(teamMember.getUser().getEmail())
                .role(teamMember.getRole())
                .roleDisplayName(teamMember.getRoleDisplayName())
                .isActive(teamMember.getIsActive())
                .joinedAt(teamMember.getJoinedAt())
                .build();
    }
}
