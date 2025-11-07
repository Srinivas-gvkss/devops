package com.gvkss.patil.user_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for password change request.
 * Contains information for changing user password.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PasswordChangeRequest {
    
    /**
     * Current password
     */
    @NotBlank(message = "Current password is required")
    private String currentPassword;
    
    /**
     * New password
     */
    @NotBlank(message = "New password is required")
    @Size(min = 8, max = 128, message = "New password must be between 8 and 128 characters")
    private String newPassword;
    
    /**
     * Confirm new password
     */
    @NotBlank(message = "Confirm password is required")
    @Size(min = 8, max = 128, message = "Confirm password must be between 8 and 128 characters")
    private String confirmPassword;
}
