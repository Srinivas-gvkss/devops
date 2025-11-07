package com.gvkss.patil.user_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for updating user profile information.
 * Contains fields that users can update in their profile.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {
    
    /**
     * User's first name
     */
    @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
    private String firstName;
    
    /**
     * User's last name
     */
    @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
    private String lastName;
    
    /**
     * User's email address
     */
    @Email(message = "Email should be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;
    
    /**
     * User's phone number
     */
    @Size(max = 20, message = "Phone number must not exceed 20 characters")
    private String phoneNumber;
    
    /**
     * Employee ID
     */
    @Size(max = 50, message = "Employee ID must not exceed 50 characters")
    private String employeeId;
    
    /**
     * Job title
     */
    @Size(max = 100, message = "Job title must not exceed 100 characters")
    private String jobTitle;
    
    /**
     * Plant location
     */
    @Size(max = 100, message = "Plant location must not exceed 100 characters")
    private String plantLocation;
    
    /**
     * Department ID
     */
    private Long departmentId;
}
