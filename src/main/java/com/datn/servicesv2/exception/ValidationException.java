package com.datn.servicesv2.exception;

import com.datn.servicesv2.dto.ErrorCode;

/**
 * Exception thrown for validation errors (400 Bad Request).
 * Used for input validation failures.
 * 
 * Example usage:
 * 
 * <pre>
 * if (username == null || username.isEmpty()) {
 *     throw new ValidationException(
 *             ErrorCode.VAL_003,
 *             "Username is required");
 * }
 * </pre>
 */
public class ValidationException extends BaseException {

    public ValidationException(ErrorCode errorCode) {
        super(errorCode);
    }

    public ValidationException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public ValidationException(ErrorCode errorCode, String message, String details) {
        super(errorCode, message, details);
    }

    /**
     * Create exception for required field missing
     */
    public static ValidationException requiredField(String fieldName) {
        return new ValidationException(
                ErrorCode.VAL_003,
                "Required field missing",
                "Field '" + fieldName + "' is required");
    }

    /**
     * Create exception for invalid field value
     */
    public static ValidationException invalidValue(String fieldName, String reason) {
        return new ValidationException(
                ErrorCode.VAL_004,
                "Invalid field value",
                "Field '" + fieldName + "': " + reason);
    }
}
