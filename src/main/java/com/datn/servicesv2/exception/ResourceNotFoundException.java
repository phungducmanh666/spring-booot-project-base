package com.datn.servicesv2.exception;

import com.datn.servicesv2.dto.ErrorCode;

/**
 * Exception thrown when a requested resource is not found (404 Not Found).
 * 
 * Example usage:
 * 
 * <pre>
 * User user = userRepository.findById(id)
 *         .orElseThrow(() -> ResourceNotFoundException.user(id));
 * </pre>
 */
public class ResourceNotFoundException extends BaseException {

    public ResourceNotFoundException(ErrorCode errorCode) {
        super(errorCode);
    }

    public ResourceNotFoundException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public ResourceNotFoundException(ErrorCode errorCode, String message, String details) {
        super(errorCode, message, details);
    }

    /**
     * Create exception for user not found
     */
    public static ResourceNotFoundException user(Long userId) {
        return new ResourceNotFoundException(
                ErrorCode.RES_001,
                "User not found",
                "User with ID " + userId + " does not exist");
    }

    /**
     * Create exception for generic resource not found
     */
    public static ResourceNotFoundException resource(String resourceType, Object id) {
        return new ResourceNotFoundException(
                ErrorCode.RES_001,
                resourceType + " not found",
                resourceType + " with ID " + id + " does not exist");
    }
}
