package com.gvkss.patil.user_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for user login request.
 * Contains credentials for user authentication.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    
    /**
     * User's email or username
     */
    @NotBlank(message = "Email or username is required")
    @Size(max = 100, message = "Email or username must not exceed 100 characters")
    private String emailOrUsername;
    
    /**
     * User's password
     */
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 128, message = "Password must be between 8 and 128 characters")
    private String password;
    
    /**
     * Remember me flag (optional)
     */
    private Boolean rememberMe;
}
