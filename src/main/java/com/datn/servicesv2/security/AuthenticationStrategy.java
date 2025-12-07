package com.datn.servicesv2.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;

/**
 * Strategy interface for different authentication methods.
 * Implementations can handle various authentication mechanisms like:
 * - Header-based permissions
 * - Token-based authentication (JWT, OAuth, etc.)
 * - Custom authentication schemes
 */
public interface AuthenticationStrategy {

    /**
     * Checks if this strategy can handle the given request.
     * 
     * @param request The HTTP request
     * @return true if this strategy can authenticate the request, false otherwise
     */
    boolean canAuthenticate(HttpServletRequest request);

    /**
     * Authenticates the request and returns an Authentication object.
     * 
     * @param request The HTTP request
     * @return Authentication object if successful, null if authentication fails
     * @throws AuthenticationException if authentication fails with an error
     */
    Authentication authenticate(HttpServletRequest request) throws AuthenticationException;

    /**
     * Returns the priority of this strategy.
     * Lower values have higher priority.
     * Used when multiple strategies can handle the same request.
     * 
     * @return Priority value (default: 100)
     */
    default int getPriority() {
        return 100;
    }

    /**
     * Returns the name of this authentication strategy.
     * 
     * @return Strategy name
     */
    String getStrategyName();
}
