package com.gvkss.patil.user_service.service;

import com.gvkss.patil.user_service.dto.UserResponse;
import com.gvkss.patil.user_service.dto.TeamResponse;
import com.gvkss.patil.user_service.entity.Department;
import com.gvkss.patil.user_service.entity.Role;
import com.gvkss.patil.user_service.entity.User;
import com.gvkss.patil.user_service.entity.UserRole;
import com.gvkss.patil.user_service.entity.TeamMember;
import com.gvkss.patil.user_service.enums.UserStatus;
import com.gvkss.patil.user_service.repository.DepartmentRepository;
import com.gvkss.patil.user_service.repository.RoleRepository;
import com.gvkss.patil.user_service.repository.UserRepository;
import com.gvkss.patil.user_service.repository.UserRoleRepository;
import com.gvkss.patil.user_service.repository.TeamMemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * User service for managing user operations.
 * Provides methods for user CRUD operations, role management, and user queries.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {
    
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final DepartmentRepository departmentRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * Get all users with pagination
     * 
     * @param pageable Pagination information
     * @return Page of users
     */
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        log.info("Fetching all users with pagination: {}", pageable);
        
        Page<User> users = userRepository.findAll(pageable);
        return users.map(this::convertToUserResponse);
    }
    
    /**
     * Get user by ID
     * 
     * @param userId The user ID
     * @return User response
     */
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        log.info("Fetching user by ID: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        
        return convertToUserResponse(user);
    }
    
    /**
     * Get user by email
     * 
     * @param email The email address
     * @return User response
     */
    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(String email) {
        log.info("Fetching user by email: {}", email);
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
        
        return convertToUserResponse(user);
    }
    
    /**
     * Get users by status
     * 
     * @param status The user status
     * @param pageable Pagination information
     * @return Page of users
     */
    @Transactional(readOnly = true)
    public Page<UserResponse> getUsersByStatus(UserStatus status, Pageable pageable) {
        log.info("Fetching users by status: {}", status);
        
        Page<User> users = userRepository.findByStatus(status, pageable);
        return users.map(this::convertToUserResponse);
    }
    
    /**
     * Get users by department
     * 
     * @param departmentId The department ID
     * @param pageable Pagination information
     * @return Page of users
     */
    @Transactional(readOnly = true)
    public Page<UserResponse> getUsersByDepartment(Long departmentId, Pageable pageable) {
        log.info("Fetching users by department ID: {}", departmentId);
        
        Page<User> users = userRepository.findByDepartmentId(departmentId, pageable);
        return users.map(this::convertToUserResponse);
    }
    
    /**
     * Get users by role
     * 
     * @param roleCode The role code
     * @param pageable Pagination information
     * @return Page of users
     */
    @Transactional(readOnly = true)
    public Page<UserResponse> getUsersByRole(String roleCode, Pageable pageable) {
        log.info("Fetching users by role: {}", roleCode);
        
        Page<User> users = userRepository.findByRoleCode(roleCode, pageable);
        return users.map(this::convertToUserResponse);
    }
    
    /**
     * Search users by name
     * 
     * @param searchTerm The search term
     * @param pageable Pagination information
     * @return Page of users
     */
    @Transactional(readOnly = true)
    public Page<UserResponse> searchUsersByName(String searchTerm, Pageable pageable) {
        log.info("Searching users by name: {}", searchTerm);
        
        Page<User> users = userRepository.findByNameContaining(searchTerm, pageable);
        return users.map(this::convertToUserResponse);
    }
    
    /**
     * Get active users
     * 
     * @param pageable Pagination information
     * @return Page of active users
     */
    @Transactional(readOnly = true)
    public Page<UserResponse> getActiveUsers(Pageable pageable) {
        log.info("Fetching active users");
        
        Page<User> users = userRepository.findActiveUsers(pageable);
        return users.map(this::convertToUserResponse);
    }
    
    /**
     * Create a new user
     * 
     * @param user The user to create
     * @return Created user response
     */
    public UserResponse createUser(User user) {
        log.info("Creating new user: {}", user.getEmail());
        
        // Validate email uniqueness
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email is already in use: " + user.getEmail());
        }
        
        // Validate username uniqueness if provided
        if (user.getUsername() != null && userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username is already in use: " + user.getUsername());
        }
        
        // Encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // Set default values
        if (user.getStatus() == null) {
            user.setStatus(UserStatus.ACTIVE);
        }
        if (user.getEnabled() == null) {
            user.setEnabled(true);
        }
        if (user.getAccountNonLocked() == null) {
            user.setAccountNonLocked(true);
        }
        if (user.getCredentialsNonExpired() == null) {
            user.setCredentialsNonExpired(true);
        }
        if (user.getFailedLoginAttempts() == null) {
            user.setFailedLoginAttempts(0);
        }
        
        User savedUser = userRepository.save(user);
        log.info("User created successfully: {}", savedUser.getEmail());
        
        return convertToUserResponse(savedUser);
    }
    
    /**
     * Create a new user with role assignment
     * 
     * @param user The user to create
     * @param roleCode The role code to assign
     * @return Created user response with role
     */
    public UserResponse createUserWithRole(User user, String roleCode) {
        log.info("Creating new user with role: {} - {}", user.getEmail(), roleCode);
        
        // Create the user first
        UserResponse userResponse = createUser(user);
        
        // Assign role if provided
        if (roleCode != null && !roleCode.trim().isEmpty()) {
            try {
                log.info("Assigning role {} to user {}", roleCode, userResponse.getId());
                return assignRoleToUser(userResponse.getId(), roleCode, true);
            } catch (Exception e) {
                log.error("Failed to assign role {} to user {}: {}", roleCode, userResponse.getId(), e.getMessage());
                // Return user even if role assignment fails
                return userResponse;
            }
        }
        
        return userResponse;
    }
    
    /**
     * Update user information
     * 
     * @param userId The user ID
     * @param updatedUser The updated user information
     * @return Updated user response
     */
    public UserResponse updateUser(Long userId, User updatedUser) {
        log.info("Updating user: {}", userId);
        
        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        
        // Update fields
        if (updatedUser.getFirstName() != null) {
            existingUser.setFirstName(updatedUser.getFirstName());
        }
        if (updatedUser.getLastName() != null) {
            existingUser.setLastName(updatedUser.getLastName());
        }
        if (updatedUser.getPhoneNumber() != null) {
            existingUser.setPhoneNumber(updatedUser.getPhoneNumber());
        }
        if (updatedUser.getEmployeeId() != null) {
            existingUser.setEmployeeId(updatedUser.getEmployeeId());
        }
        if (updatedUser.getJobTitle() != null) {
            existingUser.setJobTitle(updatedUser.getJobTitle());
        }
        if (updatedUser.getPlantLocation() != null) {
            existingUser.setPlantLocation(updatedUser.getPlantLocation());
        }
        if (updatedUser.getDepartment() != null) {
            existingUser.setDepartment(updatedUser.getDepartment());
        }
        if (updatedUser.getStatus() != null) {
            existingUser.setStatus(updatedUser.getStatus());
        }
        if (updatedUser.getEnabled() != null) {
            existingUser.setEnabled(updatedUser.getEnabled());
        }
        if (updatedUser.getAccountNonLocked() != null) {
            existingUser.setAccountNonLocked(updatedUser.getAccountNonLocked());
        }
        if (updatedUser.getCredentialsNonExpired() != null) {
            existingUser.setCredentialsNonExpired(updatedUser.getCredentialsNonExpired());
        }
        
        User savedUser = userRepository.save(existingUser);
        log.info("User updated successfully: {}", savedUser.getEmail());
        
        return convertToUserResponse(savedUser);
    }

    /**
     * Update user information with role assignment
     * 
     * @param userId The user ID
     * @param updateRequest The update request containing user data and role
     * @return Updated user response with role
     */
    public UserResponse updateUserWithRole(Long userId, com.gvkss.patil.user_service.dto.UpdateUserRequest updateRequest) {
        log.info("Updating user with role: {} - {}", userId, updateRequest.getRoleCode());
        
        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        
        // Update basic fields
        if (updateRequest.getFirstName() != null) {
            existingUser.setFirstName(updateRequest.getFirstName());
        }
        if (updateRequest.getLastName() != null) {
            existingUser.setLastName(updateRequest.getLastName());
        }
        if (updateRequest.getPhoneNumber() != null) {
            existingUser.setPhoneNumber(updateRequest.getPhoneNumber());
        }
        if (updateRequest.getEmployeeId() != null) {
            existingUser.setEmployeeId(updateRequest.getEmployeeId());
        }
        if (updateRequest.getJobTitle() != null) {
            existingUser.setJobTitle(updateRequest.getJobTitle());
        }
        if (updateRequest.getPlantLocation() != null) {
            existingUser.setPlantLocation(updateRequest.getPlantLocation());
        }
        // Only update security fields if explicitly provided
        // For enabled field, allow both enabling and disabling explicitly
        if (updateRequest.getEnabled() != null) {
            existingUser.setEnabled(updateRequest.getEnabled());
        }
        // Only allow unlocking accounts, not locking them through normal updates
        if (updateRequest.getAccountNonLocked() != null && updateRequest.getAccountNonLocked()) {
            existingUser.setAccountNonLocked(updateRequest.getAccountNonLocked());
        }
        if (updateRequest.getCredentialsNonExpired() != null && updateRequest.getCredentialsNonExpired()) {
            existingUser.setCredentialsNonExpired(updateRequest.getCredentialsNonExpired());
        }
        
        // Update password if provided
        if (updateRequest.getPassword() != null && !updateRequest.getPassword().trim().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(updateRequest.getPassword()));
            existingUser.updatePasswordChanged();
        }
        
        // Update department if provided
        if (updateRequest.getDepartmentId() != null) {
            Department department = departmentRepository.findById(updateRequest.getDepartmentId())
                    .orElseThrow(() -> new RuntimeException("Department not found: " + updateRequest.getDepartmentId()));
            existingUser.setDepartment(department);
        }
        
        // Save the updated user first
        User savedUser = userRepository.save(existingUser);
        log.info("User updated successfully: {}", savedUser.getEmail());
        
        // Update role if provided
        if (updateRequest.getRoleCode() != null && !updateRequest.getRoleCode().trim().isEmpty()) {
            try {
                log.info("Updating role for user {} to: {}", savedUser.getEmail(), updateRequest.getRoleCode());
                return assignRoleToUser(savedUser.getId(), updateRequest.getRoleCode(), true);
            } catch (Exception e) {
                log.error("Failed to update role for user {}: {}", savedUser.getEmail(), e.getMessage());
                // Return user even if role assignment fails
                return convertToUserResponse(savedUser);
            }
        }
        
        return convertToUserResponse(savedUser);
    }
    
    /**
     * Delete user (soft delete)
     * 
     * @param userId The user ID
     */
    public void deleteUser(Long userId) {
        log.info("Deleting user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        
        // Soft delete by setting status to DELETED
        user.setStatus(UserStatus.DELETED);
        user.setEnabled(false);
        userRepository.save(user);
        
        log.info("User deleted successfully: {}", user.getEmail());
    }
    
    /**
     * Activate user account
     * 
     * @param userId The user ID
     * @return Updated user response
     */
    public UserResponse activateUser(Long userId) {
        log.info("Activating user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        
        user.activate();
        User savedUser = userRepository.save(user);
        
        log.info("User activated successfully: {}", savedUser.getEmail());
        return convertToUserResponse(savedUser);
    }
    
    /**
     * Deactivate user account
     * 
     * @param userId The user ID
     * @return Updated user response
     */
    public UserResponse deactivateUser(Long userId) {
        log.info("Deactivating user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        
        user.deactivate();
        User savedUser = userRepository.save(user);
        
        log.info("User deactivated successfully: {}", savedUser.getEmail());
        return convertToUserResponse(savedUser);
    }
    
    /**
     * Lock user account
     * 
     * @param userId The user ID
     * @return Updated user response
     */
    public UserResponse lockUser(Long userId) {
        log.info("Locking user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        
        user.lock();
        User savedUser = userRepository.save(user);
        
        log.info("User locked successfully: {}", savedUser.getEmail());
        return convertToUserResponse(savedUser);
    }
    
    /**
     * Unlock user account
     * 
     * @param userId The user ID
     * @return Updated user response
     */
    public UserResponse unlockUser(Long userId) {
        log.info("Unlocking user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        
        user.unlock();
        User savedUser = userRepository.save(user);
        
        log.info("User unlocked successfully: {}", savedUser.getEmail());
        return convertToUserResponse(savedUser);
    }
    
    /**
     * Assign role to user
     * 
     * @param userId The user ID
     * @param roleCode The role code
     * @param isPrimary Whether this is the primary role
     * @return Updated user response
     */
    public UserResponse assignRoleToUser(Long userId, String roleCode, boolean isPrimary) {
        log.info("Assigning role {} to user: {}", roleCode, userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        
        Role role = roleRepository.findByCode(roleCode)
                .orElseThrow(() -> new RuntimeException("Role not found: " + roleCode));
        
        // Check if user already has this role
        if (userRoleRepository.existsByUserIdAndRoleIdAndIsActiveTrue(userId, role.getId())) {
            throw new RuntimeException("User already has this role: " + roleCode);
        }
        
        // If this is a primary role, remove primary status from other roles
        if (isPrimary) {
            List<UserRole> existingRoles = userRoleRepository.findByUserIdAndIsActiveTrue(userId);
            existingRoles.forEach(userRole -> {
                if (userRole.isPrimary()) {
                    userRole.removePrimary();
                    userRoleRepository.save(userRole);
                }
            });
        }
        
        UserRole userRole = UserRole.builder()
                .user(user)
                .role(role)
                .isActive(true)
                .isPrimary(isPrimary)
                .assignedAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        userRoleRepository.save(userRole);
        user.addUserRole(userRole);
        
        log.info("Role {} assigned to user {} successfully", roleCode, user.getEmail());
        return convertToUserResponse(user);
    }
    
    /**
     * Remove role from user
     * 
     * @param userId The user ID
     * @param roleCode The role code
     * @return Updated user response
     */
    public UserResponse removeRoleFromUser(Long userId, String roleCode) {
        log.info("Removing role {} from user: {}", roleCode, userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        
        Role role = roleRepository.findByCode(roleCode)
                .orElseThrow(() -> new RuntimeException("Role not found: " + roleCode));
        
        UserRole userRole = userRoleRepository.findByUserIdAndRoleId(userId, role.getId())
                .orElseThrow(() -> new RuntimeException("User does not have this role: " + roleCode));
        
        userRole.deactivate();
        userRoleRepository.save(userRole);
        
        log.info("Role {} removed from user {} successfully", roleCode, user.getEmail());
        return convertToUserResponse(user);
    }
    
    /**
     * Assign department to user
     * 
     * @param userId The user ID
     * @param departmentId The department ID
     * @return Updated user response
     */
    public UserResponse assignDepartmentToUser(Long userId, Long departmentId) {
        log.info("Assigning department {} to user: {}", departmentId, userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));
        
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("Department not found with ID: " + departmentId));
        
        user.setDepartment(department);
        User savedUser = userRepository.save(user);
        
        log.info("Department {} assigned to user {} successfully", department.getName(), user.getEmail());
        return convertToUserResponse(savedUser);
    }
    
    /**
     * Get user statistics
     * 
     * @return User statistics
     */
    @Transactional(readOnly = true)
    public UserStatistics getUserStatistics() {
        log.info("Fetching user statistics");
        
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countActiveUsers();
        long lockedUsers = userRepository.findLockedUsers().size();
        
        return UserStatistics.builder()
                .totalUsers(totalUsers)
                .activeUsers(activeUsers)
                .lockedUsers(lockedUsers)
                .inactiveUsers(totalUsers - activeUsers)
                .build();
    }
    
    /**
     * Update user availability status
     * 
     * @param userId The user ID
     * @param status The availability status
     * @param reason The reason for status change
     * @return true if updated successfully
     */
    @Transactional
    public boolean updateAvailabilityStatus(Long userId, String status, String reason) {
        log.info("Updating availability status for user {} to {} (reason: {})", userId, status, reason);
        
        try {
            User user = userRepository.findById(userId)
                    .orElse(null);
            
            if (user == null) {
                log.warn("User not found with ID: {}", userId);
                return false;
            }
            
            // Store old status for logging
            String oldStatus = user.getAvailabilityStatus();
            
            // Update availability status
            user.setAvailabilityStatus(status);
            
            // Update last status change timestamp
            user.setLastStatusChange(LocalDateTime.now());
            
            // Save status reason if provided
            if (reason != null && !reason.trim().isEmpty()) {
                user.setStatusReason(reason);
            } else {
                user.setStatusReason(null);
            }
            
            // Update the updatedAt timestamp
            user.setUpdatedAt(LocalDateTime.now());
            
            userRepository.save(user);
            
            log.info("Successfully updated availability status for user {} from {} to {} (reason: {})", 
                    userId, oldStatus, status, reason);
            return true;
            
        } catch (Exception e) {
            log.error("Error updating availability status for user {}: {}", userId, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Get teams for a specific user
     * 
     * @param userId The user ID
     * @return List of teams the user belongs to
     */
    @Transactional(readOnly = true)
    public List<TeamResponse> getUserTeams(Long userId) {
        log.info("Fetching teams for user: {}", userId);
        
        // Check if user exists
        if (!userRepository.existsById(userId)) {
            log.warn("User not found with ID: {}", userId);
            throw new RuntimeException("User not found with ID: " + userId);
        }
        
        // Get team memberships for the user
        List<TeamMember> teamMembers = teamMemberRepository.findByUserIdAndIsActiveTrue(userId);
        
        // Convert to TeamResponse DTOs
        List<TeamResponse> teams = teamMembers.stream()
                .map(teamMember -> {
                    var team = teamMember.getTeam();
                    return TeamResponse.builder()
                            .id(team.getId())
                            .name(team.getName())
                            .description(team.getDescription())
                            .departmentId(team.getDepartment() != null ? team.getDepartment().getId() : null)
                            .teamLeadId(team.getTeamLead() != null ? team.getTeamLead().getId() : null)
                            .isActive(team.isActive())
                            .createdAt(team.getCreatedAt())
                            .updatedAt(team.getUpdatedAt())
                            .build();
                })
                .collect(java.util.stream.Collectors.toList());
        
        log.info("Found {} teams for user: {}", teams.size(), userId);
        return teams;
    }
    
    /**
     * Convert User entity to UserResponse DTO
     * 
     * @param user The user entity
     * @return User response DTO
     */
    private UserResponse convertToUserResponse(User user) {
        List<UserResponse.RoleInfo> roleInfos = user.getActiveRoles().stream()
                .map(userRole -> UserResponse.RoleInfo.builder()
                        .id(userRole.getRole().getId())
                        .name(userRole.getRole().getName())
                        .code(userRole.getRole().getCode())
                        .description(userRole.getRole().getDescription())
                        .accessLevel(userRole.getRole().getAccessLevel())
                        .isPrimary(userRole.isPrimary())
                        .isActive(userRole.isActive())
                        .assignedAt(userRole.getAssignedAt())
                        .build())
                .toList();
        
        UserResponse.DepartmentInfo departmentInfo = null;
        if (user.getDepartment() != null) {
            departmentInfo = UserResponse.DepartmentInfo.builder()
                    .id(user.getDepartment().getId())
                    .name(user.getDepartment().getName())
                    .code(user.getDepartment().getCode())
                    .description(user.getDepartment().getDescription())
                    .departmentType(user.getDepartment().getDepartmentType().name())
                    .headId(user.getDepartment().getHeadId())
                    .isActive(user.getDepartment().isActive())
                    .location(user.getDepartment().getLocation())
                    .build();
        }
        
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .fullName(user.getFullName())
                .phoneNumber(user.getPhoneNumber())
                .employeeId(user.getEmployeeId())
                .jobTitle(user.getJobTitle())
                .plantLocation(user.getPlantLocation())
                .status(user.getStatus().name())
                .availabilityStatus(user.getAvailabilityStatus())
                .lastStatusChange(user.getLastStatusChange()) // Can be null if migration hasn't run
                .statusReason(user.getStatusReason()) // Can be null if migration hasn't run
                .enabled(user.getEnabled())
                .accountNonLocked(user.getAccountNonLocked())
                .credentialsNonExpired(user.getCredentialsNonExpired())
                .failedLoginAttempts(user.getFailedLoginAttempts())
                .lockedAt(user.getLockedAt())
                .lastLoginAt(user.getLastLoginAt())
                .passwordChangedAt(user.getPasswordChangedAt())
                .roles(roleInfos)
                .department(departmentInfo)
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .createdBy(user.getCreatedBy())
                .updatedBy(user.getUpdatedBy())
                .profileCompletionPercentage(user.calculateProfileCompletionPercentage())
                .isProfileComplete(user.isProfileComplete())
                .build();
    }
    
    /**
     * User statistics class
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class UserStatistics {
        private long totalUsers;
        private long activeUsers;
        private long inactiveUsers;
        private long lockedUsers;
    }
}
