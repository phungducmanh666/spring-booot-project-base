package com.datn.servicesv2.exception;

import com.datn.servicesv2.dto.ErrorCode;

/**
 * Exception thrown when authorization fails (403 Forbidden).
 * Used for access control violations where user is authenticated
 * but doesn't have sufficient permissions or roles.
 * 
 * Example usage:
 * 
 * <pre>
 * if (!user.hasRole("ADMIN")) {
 *     throw new AuthorizationException(
 *             ErrorCode.AUTHZ_002,
 *             "Admin role required",
 *             "User only has USER role");
 * }
 * </pre>
 */
public class AuthorizationException extends BaseException {

    public AuthorizationException(ErrorCode errorCode) {
        super(errorCode);
    }

    public AuthorizationException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public AuthorizationException(ErrorCode errorCode, String message, String details) {
        super(errorCode, message, details);
    }

    /**
     * Create exception for insufficient permissions
     */
    public static AuthorizationException insufficientPermissions(String requiredPermission) {
        return new AuthorizationException(
                ErrorCode.AUTHZ_002,
                "Insufficient permissions",
                "Required permission: " + requiredPermission);
    }

    /**
     * Create exception for insufficient roles
     */
    public static AuthorizationException insufficientRoles(String requiredRole) {
        return new AuthorizationException(
                ErrorCode.AUTHZ_003,
                "Insufficient roles",
                "Required role: " + requiredRole);
    }
}
