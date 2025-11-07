package com.gvkss.patil.ticket_service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Standard API response wrapper for the Ticket Service.
 * Provides consistent response format across all endpoints.
 * 
 * @author gvkss team
 * @version 1.0
 * @since 2024
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    
    /**
     * Response status (success, error, warning)
     */
    private String status;
    
    /**
     * HTTP status code
     */
    private Integer statusCode;
    
    /**
     * Response message
     */
    private String message;
    
    /**
     * Response data (generic type)
     */
    private T data;
    
    /**
     * Error details (if any)
     */
    private Object error;
    
    /**
     * Response timestamp
     */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
    
    /**
     * Request path (for debugging)
     */
    private String path;
    
    /**
     * Response metadata (pagination info, etc.)
     */
    private Object metadata;
    
    /**
     * Create a successful response with data
     * 
     * @param data The response data
     * @param message Success message
     * @param <T> Data type
     * @return Success response
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .status("success")
                .statusCode(200)
                .message(message)
                .data(data)
                .build();
    }
    
    /**
     * Create a successful response with data and metadata
     * 
     * @param data The response data
     * @param message Success message
     * @param metadata Response metadata
     * @param <T> Data type
     * @return Success response
     */
    public static <T> ApiResponse<T> success(T data, String message, Object metadata) {
        return ApiResponse.<T>builder()
                .status("success")
                .statusCode(200)
                .message(message)
                .data(data)
                .metadata(metadata)
                .build();
    }
    
    /**
     * Create a successful response without data
     * 
     * @param message Success message
     * @return Success response
     */
    public static ApiResponse<Void> success(String message) {
        return ApiResponse.<Void>builder()
                .status("success")
                .statusCode(200)
                .message(message)
                .build();
    }
    
    /**
     * Create a created (201) response
     * 
     * @param data The created resource
     * @param message Success message
     * @param <T> Data type
     * @return Created response
     */
    public static <T> ApiResponse<T> created(T data, String message) {
        return ApiResponse.<T>builder()
                .status("success")
                .statusCode(201)
                .message(message)
                .data(data)
                .build();
    }
    
    /**
     * Create an error response
     * 
     * @param message Error message
     * @param statusCode HTTP status code
     * @return Error response
     */
    public static ApiResponse<Void> error(String message, Integer statusCode) {
        return ApiResponse.<Void>builder()
                .status("error")
                .statusCode(statusCode)
                .message(message)
                .build();
    }
    
    /**
     * Create an error response with details
     * 
     * @param message Error message
     * @param statusCode HTTP status code
     * @param error Error details
     * @return Error response
     */
    public static ApiResponse<Void> error(String message, Integer statusCode, Object error) {
        return ApiResponse.<Void>builder()
                .status("error")
                .statusCode(statusCode)
                .message(message)
                .error(error)
                .build();
    }
    
    /**
     * Create an error response with path
     * 
     * @param message Error message
     * @param statusCode HTTP status code
     * @param path Request path
     * @return Error response
     */
    public static ApiResponse<Void> error(String message, Integer statusCode, String path) {
        return ApiResponse.<Void>builder()
                .status("error")
                .statusCode(statusCode)
                .message(message)
                .path(path)
                .build();
    }
    
    /**
     * Create a validation error response
     * 
     * @param message Error message
     * @param validationErrors Validation error details
     * @return Validation error response
     */
    public static ApiResponse<Void> validationError(String message, Object validationErrors) {
        return ApiResponse.<Void>builder()
                .status("error")
                .statusCode(400)
                .message(message)
                .error(validationErrors)
                .build();
    }
    
    /**
     * Create a not found response
     * 
     * @param message Not found message
     * @return Not found response
     */
    public static ApiResponse<Void> notFound(String message) {
        return ApiResponse.<Void>builder()
                .status("error")
                .statusCode(404)
                .message(message)
                .build();
    }
    
    /**
     * Create an unauthorized response
     * 
     * @param message Unauthorized message
     * @return Unauthorized response
     */
    public static ApiResponse<Void> unauthorized(String message) {
        return ApiResponse.<Void>builder()
                .status("error")
                .statusCode(401)
                .message(message)
                .build();
    }
    
    /**
     * Create a forbidden response
     * 
     * @param message Forbidden message
     * @return Forbidden response
     */
    public static ApiResponse<Void> forbidden(String message) {
        return ApiResponse.<Void>builder()
                .status("error")
                .statusCode(403)
                .message(message)
                .build();
    }
    
    /**
     * Create a conflict response
     * 
     * @param message Conflict message
     * @return Conflict response
     */
    public static ApiResponse<Void> conflict(String message) {
        return ApiResponse.<Void>builder()
                .status("error")
                .statusCode(409)
                .message(message)
                .build();
    }
    
    /**
     * Create an internal server error response
     * 
     * @param message Error message
     * @return Internal server error response
     */
    public static ApiResponse<Void> internalServerError(String message) {
        return ApiResponse.<Void>builder()
                .status("error")
                .statusCode(500)
                .message(message)
                .build();
    }
}
