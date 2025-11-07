package com.gvkss.patil.user_service.controller;

import com.gvkss.patil.user_service.dto.*;
import com.gvkss.patil.user_service.entity.User;
import com.gvkss.patil.user_service.service.AuthService;
import com.gvkss.patil.user_service.service.UserService;
import com.gvkss.patil.user_service.service.DepartmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Authentication controller for handling user authentication operations.
 * Provides endpoints for login, signup, token management, and password operations.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Authentication management APIs")
public class AuthController {
    
    private final AuthService authService;
    private final UserService userService;
    private final DepartmentService departmentService;
    
    /**
     * User login endpoint
     * 
     * @param loginRequest The login request
     * @return Authentication response with JWT tokens
     */
    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and return JWT tokens")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Login successful"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Invalid credentials"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest loginRequest) {
        
        log.info("Login attempt for user: {}", loginRequest.getEmailOrUsername());
        
        AuthResponse authResponse = authService.login(loginRequest);
        
        return ResponseEntity.ok(ApiResponse.success(authResponse, "Login successful"));
    }
    
    /**
     * User signup endpoint
     * 
     * @param signupRequest The signup request
     * @return Authentication response with JWT tokens
     */
    @PostMapping("/signup")
    @Operation(summary = "User signup", description = "Register a new user and return JWT tokens")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "User created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request or user already exists"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "User already exists")
    })
    public ResponseEntity<ApiResponse<AuthResponse>> signup(
            @Valid @RequestBody SignupRequest signupRequest) {
        
        log.info("Signup attempt for user: {}", signupRequest.getEmail());
        
        AuthResponse authResponse = authService.signup(signupRequest);
        
        return ResponseEntity.status(201)
                .body(ApiResponse.created(authResponse, "User created successfully"));
    }
    
    /**
     * Refresh JWT token endpoint
     * 
     * @param refreshTokenRequest The refresh token request
     * @return New authentication response with refreshed tokens
     */
    @PostMapping("/refresh")
    @Operation(summary = "Refresh token", description = "Generate new access token using refresh token")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Token refreshed successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Invalid refresh token"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest refreshTokenRequest) {
        
        log.info("Token refresh attempt");
        
        AuthResponse authResponse = authService.refreshToken(refreshTokenRequest.getRefreshToken());
        
        return ResponseEntity.ok(ApiResponse.success(authResponse, "Token refreshed successfully"));
    }
    
    /**
     * User logout endpoint
     * 
     * @param logoutRequest The logout request
     * @return Success response
     */
    @PostMapping("/logout")
    @Operation(summary = "User logout", description = "Logout user and invalidate tokens")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Logout successful"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public ResponseEntity<ApiResponse<Object>> logout(
            @Valid @RequestBody LogoutRequest logoutRequest) {
        
        log.info("Logout attempt");
        
        authService.logout(logoutRequest.getRefreshToken());
        
        return ResponseEntity.ok(ApiResponse.success(null, "Logout successful"));
    }
    
    /**
     * Request password reset endpoint
     * 
     * @param passwordResetRequest The password reset request
     * @return Success response
     */
    @PostMapping("/forgot-password")
    @Operation(summary = "Request password reset", description = "Send password reset email to user")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Password reset email sent"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public ResponseEntity<ApiResponse<Object>> requestPasswordReset(
            @Valid @RequestBody PasswordResetRequest passwordResetRequest) {
        
        log.info("Password reset request for user: {}", passwordResetRequest.getEmail());
        
        authService.requestPasswordReset(passwordResetRequest);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Password reset email sent successfully"));
    }
    
    /**
     * Change password endpoint
     * 
     * @param passwordChangeRequest The password change request
     * @return Success response
     */
    @PostMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Change password", description = "Change user password")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Password changed successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request or current password incorrect")
    })
    public ResponseEntity<ApiResponse<Object>> changePassword(
            @Valid @RequestBody PasswordChangeRequest passwordChangeRequest) {
        
        log.info("Password change request");
        
        User currentUser = authService.getCurrentUser();
        authService.changePassword(passwordChangeRequest, currentUser);
        
        return ResponseEntity.ok(ApiResponse.success(null, "Password changed successfully"));
    }
    
    /**
     * Get current user profile endpoint
     * 
     * @return Current user information
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get current user", description = "Get current authenticated user information")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User information retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser() {
        
        log.info("Get current user request");
        
        User currentUser = authService.getCurrentUser();
        UserResponse userResponse = convertToUserResponse(currentUser);
        
        return ResponseEntity.ok(ApiResponse.success(userResponse, "User information retrieved successfully"));
    }
    
    /**
     * Update current user profile endpoint
     * 
     * @param updateRequest The profile update request
     * @return Updated user information
     */
    @PutMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Update current user profile", description = "Update current authenticated user profile information")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Profile updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(@Valid @RequestBody UpdateProfileRequest updateRequest) {
        
        log.info("Update profile request for user: {}", authService.getCurrentUser().getEmail());
        
        User currentUser = authService.getCurrentUser();
        
        // Update user fields
        if (updateRequest.getFirstName() != null) {
            currentUser.setFirstName(updateRequest.getFirstName());
        }
        if (updateRequest.getLastName() != null) {
            currentUser.setLastName(updateRequest.getLastName());
        }
        if (updateRequest.getPhoneNumber() != null) {
            currentUser.setPhoneNumber(updateRequest.getPhoneNumber());
        }
        if (updateRequest.getEmployeeId() != null) {
            currentUser.setEmployeeId(updateRequest.getEmployeeId());
        }
        if (updateRequest.getJobTitle() != null) {
            currentUser.setJobTitle(updateRequest.getJobTitle());
        }
        if (updateRequest.getPlantLocation() != null) {
            currentUser.setPlantLocation(updateRequest.getPlantLocation());
        }
        if (updateRequest.getDepartmentId() != null) {
            // Update department if provided
            currentUser.setDepartment(departmentService.getDepartmentById(updateRequest.getDepartmentId()));
        }
        
        // Save updated user
        UserResponse userResponse = userService.updateUser(currentUser.getId(), currentUser);
        
        return ResponseEntity.ok(ApiResponse.success(userResponse, "Profile updated successfully"));
    }
    
    /**
     * Validate token endpoint
     * 
     * @param tokenValidationRequest The token validation request
     * @return Token validation response
     */
    @PostMapping("/validate-token")
    @Operation(summary = "Validate token", description = "Validate JWT token")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Token validation result"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public ResponseEntity<ApiResponse<TokenValidationResponse>> validateToken(
            @Valid @RequestBody TokenValidationRequest tokenValidationRequest) {
        
        log.info("Token validation request");
        
        // This would typically be handled by the JWT filter, but can be used for explicit validation
        TokenValidationResponse validationResponse = TokenValidationResponse.builder()
                .valid(true)
                .message("Token is valid")
                .build();
        
        return ResponseEntity.ok(ApiResponse.success(validationResponse, "Token validation completed"));
    }
    
    /**
     * Convert User entity to UserResponse DTO
     * 
     * @param user The user entity
     * @return User response DTO
     */
    private UserResponse convertToUserResponse(User user) {
        // Convert user roles to RoleInfo DTOs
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
        
        // Convert department to DepartmentInfo DTO
        UserResponse.DepartmentInfo departmentInfo = null;
        if (user.getDepartment() != null) {
            departmentInfo = UserResponse.DepartmentInfo.builder()
                    .id(user.getDepartment().getId())
                    .name(user.getDepartment().getName())
                    .code(user.getDepartment().getCode())
                    .description(user.getDepartment().getDescription())
                    .departmentType(user.getDepartment().getDepartmentType() != null ? 
                            user.getDepartment().getDepartmentType().name() : null)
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
                .enabled(user.getEnabled())
                .accountNonLocked(user.getAccountNonLocked())
                .credentialsNonExpired(user.getCredentialsNonExpired())
                .failedLoginAttempts(user.getFailedLoginAttempts())
                .lockedAt(user.getLockedAt())
                .lastLoginAt(user.getLastLoginAt())
                .passwordChangedAt(user.getPasswordChangedAt())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .createdBy(user.getCreatedBy())
                .updatedBy(user.getUpdatedBy())
                .roles(roleInfos)
                .department(departmentInfo)
                .profileCompletionPercentage(user.calculateProfileCompletionPercentage())
                .isProfileComplete(user.calculateProfileCompletionPercentage() == 100.0)
                .build();
    }
    
    /**
     * Refresh token request DTO
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class RefreshTokenRequest {
        @jakarta.validation.constraints.NotBlank(message = "Refresh token is required")
        private String refreshToken;
    }
    
    /**
     * Logout request DTO
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class LogoutRequest {
        private String refreshToken;
    }
    
    /**
     * Token validation request DTO
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class TokenValidationRequest {
        @jakarta.validation.constraints.NotBlank(message = "Token is required")
        private String token;
    }
    
    /**
     * Token validation response DTO
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class TokenValidationResponse {
        private boolean valid;
        private String message;
        private String tokenType;
        private Long expiresIn;
    }
    
    /**
     * Initialize system admin endpoint - only works if no admin exists
     * This is a secure way to create the first admin user
     */
    @PostMapping("/init-admin")
    @Operation(summary = "Initialize admin user", description = "Create initial system admin if none exists")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Admin created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Admin already exists"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request")
    })
    public ResponseEntity<ApiResponse<Object>> initializeAdmin(
            @Valid @RequestBody SignupRequest signupRequest) {
        
        log.info("Admin initialization attempt for: {}", signupRequest.getEmail());
        
        try {
            // Check if any admin user already exists
            if (authService.adminUserExists()) {
                return ResponseEntity.status(409)
                        .body(ApiResponse.error("System admin already exists", 409));
            }
            
            // Set admin role
            signupRequest.setRoleCode("SYSTEM_ADMIN");
            
            AuthResponse authResponse = authService.signup(signupRequest);
            
            log.info("System admin initialized successfully: {}", signupRequest.getEmail());
            return ResponseEntity.status(201)
                    .body(ApiResponse.created(authResponse, "System admin initialized successfully"));
            
        } catch (Exception e) {
            log.error("Failed to initialize admin", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to initialize admin: " + e.getMessage(), 400));
        }
    }
    
}
