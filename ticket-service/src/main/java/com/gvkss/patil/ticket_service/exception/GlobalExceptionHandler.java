package com.gvkss.patil.ticket_service.exception;

import com.gvkss.patil.ticket_service.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Global exception handler for the Ticket Service.
 * Handles exceptions and converts them to appropriate HTTP responses.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    /**
     * Handle authentication-related RuntimeExceptions
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<Void>> handleRuntimeException(RuntimeException ex) {
        log.error("Runtime exception occurred: {}", ex.getMessage());
        
        // Check if it's an authentication error
        if (ex.getMessage() != null && ex.getMessage().contains("Authentication required")) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("Authentication required", 401));
        }
        
        // Generic server error for other runtime exceptions
        return ResponseEntity.status(500)
                .body(ApiResponse.error("Internal server error", 500));
    }
    
    /**
     * Handle general exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(Exception ex) {
        log.error("Unexpected exception occurred", ex);
        return ResponseEntity.status(500)
                .body(ApiResponse.error("Internal server error", 500));
    }
}