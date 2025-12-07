package com.datn.servicesv2.dto;

/**
 * Standardized error codes for the application.
 * Format: CATEGORY_NUMBER
 * 
 * Categories:
 * - AUTH: Authentication errors (001-010)
 * - AUTHZ: Authorization errors (001-010)
 * - VAL: Validation errors (001-010)
 * - RES: Resource errors (001-010)
 * - SYS: System errors (001-010)
 */
public enum ErrorCode {

    // Authentication Errors (AUTH_001 - AUTH_015)
    AUTH_001("AUTH_001", "Authentication required"),
    AUTH_002("AUTH_002", "Invalid credentials"),
    AUTH_003("AUTH_003", "Invalid token"),
    AUTH_004("AUTH_004", "Token expired"),
    AUTH_005("AUTH_005", "Missing authentication headers"),
    AUTH_006("AUTH_006", "Invalid authentication strategy"),
    AUTH_007("AUTH_007", "Authentication failed"),

    // Login-specific errors
    AUTH_USER_NOT_FOUND("AUTH_008", "User not found"),
    AUTH_INVALID_CREDENTIALS("AUTH_009", "Invalid credentials"),
    AUTH_ACCOUNT_NOT_ACTIVATED("AUTH_010", "Account not activated"),
    AUTH_ACCOUNT_LOCKED("AUTH_011", "Account locked"),
    AUTH_ACCOUNT_DISABLED("AUTH_012", "Account disabled"),

    // Authorization Errors (AUTHZ_001 - AUTHZ_010)
    AUTHZ_001("AUTHZ_001", "Access denied"),
    AUTHZ_002("AUTHZ_002", "Insufficient permissions"),
    AUTHZ_003("AUTHZ_003", "Insufficient roles"),
    AUTHZ_004("AUTHZ_004", "Resource access forbidden"),

    // Validation Errors (VAL_001 - VAL_010)
    VAL_001("VAL_001", "Validation failed"),
    VAL_002("VAL_002", "Invalid input format"),
    VAL_003("VAL_003", "Required field missing"),
    VAL_004("VAL_004", "Invalid field value"),
    VAL_005("VAL_005", "Field length exceeded"),

    // Resource Errors (RES_001 - RES_010)
    RES_001("RES_001", "Resource not found"),
    RES_002("RES_002", "Resource already exists"),
    RES_003("RES_003", "Resource conflict"),
    RES_004("RES_004", "Resource deleted"),

    // System Errors (SYS_001 - SYS_010)
    SYS_001("SYS_001", "Internal server error"),
    SYS_002("SYS_002", "Service unavailable"),
    SYS_003("SYS_003", "Database error"),
    SYS_004("SYS_004", "External service error"),
    SYS_005("SYS_005", "Configuration error");

    private final String code;
    private final String defaultMessage;

    ErrorCode(String code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    public String getCode() {
        return code;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }

    @Override
    public String toString() {
        return code;
    }
}
