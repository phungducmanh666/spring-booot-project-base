package com.datn.servicesv2.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standardized error response structure.
 * 
 * Example response:
 * 
 * <pre>
 * {
 *   "success": false,
 *   "timestamp": "2025-12-07T09:35:00",
 *   "error": {
 *     "code": "AUTH_001",
 *     "message": "Authentication required",
 *     "details": "No authentication headers found",
 *     "path": "/api/users",
 *     "method": "GET"
 *   }
 * }
 * </pre>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    /**
     * Always false for error responses
     */
    @Builder.Default
    private boolean success = false;

    /**
     * Timestamp when error occurred
     */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    /**
     * Error details object
     */
    private ErrorDetails error;

    /**
     * Nested error details
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ErrorDetails {
        /**
         * Error code (e.g., AUTH_001, VAL_001)
         */
        private String code;

        /**
         * User-friendly error message
         */
        private String message;

        /**
         * Technical details (optional)
         */
        private String details;

        /**
         * HTTP status code
         */
        private Integer status;

        /**
         * Request path where error occurred
         */
        private String path;

        /**
         * HTTP method
         */
        private String method;

        /**
         * Validation errors (for validation failures)
         */
        private Map<String, String> validationErrors;
    }

    /**
     * Create error response with code and message
     */
    public static ErrorResponse of(String code, String message, Integer status, String path, String method) {
        return ErrorResponse.builder()
                .success(false)
                .timestamp(LocalDateTime.now())
                .error(ErrorDetails.builder()
                        .code(code)
                        .message(message)
                        .status(status)
                        .path(path)
                        .method(method)
                        .build())
                .build();
    }

    /**
     * Create error response with code, message, and details
     */
    public static ErrorResponse of(String code, String message, String details, Integer status, String path,
            String method) {
        return ErrorResponse.builder()
                .success(false)
                .timestamp(LocalDateTime.now())
                .error(ErrorDetails.builder()
                        .code(code)
                        .message(message)
                        .details(details)
                        .status(status)
                        .path(path)
                        .method(method)
                        .build())
                .build();
    }

    /**
     * Create error response with validation errors
     */
    public static ErrorResponse ofValidation(String code, String message, Map<String, String> validationErrors,
            Integer status, String path, String method) {
        return ErrorResponse.builder()
                .success(false)
                .timestamp(LocalDateTime.now())
                .error(ErrorDetails.builder()
                        .code(code)
                        .message(message)
                        .validationErrors(validationErrors)
                        .status(status)
                        .path(path)
                        .method(method)
                        .build())
                .build();
    }
}
