package com.datn.servicesv2.security.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for authentication header keys.
 * These can be customized via environment variables or application.yml
 * 
 * Environment variables (highest priority):
 * - AUTH_HEADER_USER_ID
 * - AUTH_HEADER_USERNAME
 * - AUTH_HEADER_USER_EMAIL
 * - AUTH_HEADER_PERMISSIONS
 * - AUTH_HEADER_ROLES
 * - AUTH_HEADER_AUTHORIZATION
 * 
 * Example in .env:
 * AUTH_HEADER_USER_ID=X-User-Id
 * AUTH_HEADER_USERNAME=X-User-Name
 */
@Configuration
@ConfigurationProperties(prefix = "auth.header")
@Getter
@Setter
public class AuthHeaderProperties {

    /**
     * Header name for user ID
     * Default: X-User-Id
     */
    private String userId = "X-User-Id";

    /**
     * Header name for username
     * Default: X-User-Name
     */
    private String username = "X-User-Name";

    /**
     * Header name for user email
     * Default: X-User-Email
     */
    private String userEmail = "X-User-Email";

    /**
     * Header name for permissions (comma-separated)
     * Default: X-User-Permissions
     */
    private String permissions = "X-User-Permissions";

    /**
     * Header name for roles (comma-separated)
     * Default: X-User-Roles
     */
    private String roles = "X-User-Roles";

    /**
     * Header name for authorization token
     * Default: Authorization
     */
    private String authorization = "Authorization";

    /**
     * Bearer token prefix
     * Default: Bearer
     */
    private String bearerPrefix = "Bearer ";

    /**
     * Whether to enable header-based authentication
     * Default: true
     */
    private boolean headerAuthEnabled = true;

    /**
     * Whether to enable token-based authentication
     * Default: true
     */
    private boolean tokenAuthEnabled = true;
}
