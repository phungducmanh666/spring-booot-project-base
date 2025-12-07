package com.datn.servicesv2.security.strategy;

import com.datn.servicesv2.security.AuthenticationException;
import com.datn.servicesv2.security.AuthenticationStrategy;
import com.datn.servicesv2.security.UserAuthenticationDetails;
import com.datn.servicesv2.security.config.AuthHeaderProperties;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Base64;
import java.util.HashSet;
import java.util.Set;

/**
 * Authentication strategy that validates and processes JWT or custom tokens.
 * Extracts the token from the Authorization header and validates it.
 * 
 * Expected header format:
 * Authorization: Bearer <token>
 * 
 * This is a basic implementation. In production, you should:
 * - Use a proper JWT library (e.g., jjwt, auth0-java-jwt)
 * - Validate token signature
 * - Check token expiration
 * - Verify token issuer
 * - Use a secret key from configuration
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TokenAuthenticationStrategy implements AuthenticationStrategy {

    private final AuthHeaderProperties headerProperties;

    @Override
    public boolean canAuthenticate(HttpServletRequest request) {
        // Check if token auth is enabled
        if (!headerProperties.isTokenAuthEnabled()) {
            log.debug("Token-based authentication is disabled");
            return false;
        }

        String authHeader = request.getHeader(headerProperties.getAuthorization());
        boolean canAuth = authHeader != null && authHeader.startsWith(headerProperties.getBearerPrefix());

        if (canAuth) {
            log.debug("Token-based authentication detected");
        }

        return canAuth;
    }

    @Override
    public Authentication authenticate(HttpServletRequest request) throws AuthenticationException {
        try {
            // Extract token from header using configured header name
            String authHeader = request.getHeader(headerProperties.getAuthorization());
            if (authHeader == null || !authHeader.startsWith(headerProperties.getBearerPrefix())) {
                throw new AuthenticationException(
                        String.format("Invalid authorization header format. Expected: %s %s<token>",
                                headerProperties.getAuthorization(),
                                headerProperties.getBearerPrefix()));
            }

            String token = authHeader.substring(headerProperties.getBearerPrefix().length()).trim();

            if (token.isEmpty()) {
                throw new AuthenticationException("Token is empty");
            }

            // Validate and parse token
            UserAuthenticationDetails userDetails = validateAndParseToken(token);

            // Create authorities from permissions and roles
            Set<SimpleGrantedAuthority> authorities = new HashSet<>();

            // Add permissions with PERMISSION_ prefix
            if (userDetails.getPermissions() != null) {
                userDetails.getPermissions()
                        .forEach(perm -> authorities.add(new SimpleGrantedAuthority("PERMISSION_" + perm)));
            }

            // Add roles with ROLE_ prefix (Spring Security convention)
            if (userDetails.getRoles() != null) {
                userDetails.getRoles().forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role)));
            }

            log.info("Successfully authenticated user '{}' via token with {} permissions and {} roles",
                    userDetails.getUsername(),
                    userDetails.getPermissions() != null ? userDetails.getPermissions().size() : 0,
                    userDetails.getRoles() != null ? userDetails.getRoles().size() : 0);

            // Create and return authentication token
            return new UsernamePasswordAuthenticationToken(
                    userDetails,
                    token,
                    authorities);

        } catch (AuthenticationException e) {
            log.error("Token authentication failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during token authentication", e);
            throw new AuthenticationException("Token authentication failed", e);
        }
    }

    @Override
    public int getPriority() {
        // Lower priority (higher number) than header-based auth
        return 100;
    }

    @Override
    public String getStrategyName() {
        return "TokenAuthentication";
    }

    /**
     * Validates and parses the token to extract user details.
     * 
     * TODO: Replace this with proper JWT validation using a library like jjwt
     * This is a simplified implementation for demonstration purposes.
     * 
     * @param token The authentication token
     * @return UserAuthenticationDetails extracted from the token
     * @throws AuthenticationException if token is invalid
     */
    private UserAuthenticationDetails validateAndParseToken(String token) throws AuthenticationException {
        try {
            // TODO: Implement proper JWT validation here
            // For now, this is a placeholder implementation

            // Example: Parse a simple Base64-encoded token (NOT SECURE - for demo only)
            // In production, use a proper JWT library

            // Check if token looks like a JWT (has 3 parts separated by dots)
            String[] parts = token.split("\\.");
            if (parts.length == 3) {
                // This looks like a JWT - parse it properly
                return parseJwtToken(token);
            } else {
                // For demo purposes, treat as a simple token
                return parseSimpleToken(token);
            }

        } catch (Exception e) {
            log.error("Failed to parse token", e);
            throw new AuthenticationException("Invalid token format", e);
        }
    }

    /**
     * Parse a JWT token (placeholder implementation).
     * 
     * TODO: Implement proper JWT parsing with signature validation
     * 
     * @param token JWT token
     * @return User authentication details
     */
    private UserAuthenticationDetails parseJwtToken(String token) throws AuthenticationException {
        try {
            // TODO: Use a JWT library to properly decode and validate the token
            // For now, this is a basic implementation without validation

            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                throw new AuthenticationException("Invalid JWT format");
            }

            // Decode payload (second part)
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]));

            log.debug("JWT payload: {}", payload);

            // TODO: Parse JSON payload and extract user information
            // For now, return a mock user
            return UserAuthenticationDetails.builder()
                    .userId(1L)
                    .username("jwt_user")
                    .email("jwt_user@example.com")
                    .permissions(Set.of("READ", "WRITE"))
                    .roles(Set.of("USER"))
                    .active(true)
                    .metadata("Parsed from JWT token")
                    .build();

        } catch (IllegalArgumentException e) {
            throw new AuthenticationException("Failed to decode JWT token", e);
        }
    }

    /**
     * Parse a simple custom token format (for demo/testing purposes).
     * 
     * Format: base64(userId:username:email:permissions:roles)
     * Example: base64("1:john:john@example.com:READ,WRITE:USER,ADMIN")
     * 
     * @param token Simple token
     * @return User authentication details
     */
    private UserAuthenticationDetails parseSimpleToken(String token) throws AuthenticationException {
        try {
            // Decode base64 token
            String decoded = new String(Base64.getDecoder().decode(token));
            String[] parts = decoded.split(":");

            if (parts.length < 3) {
                throw new AuthenticationException("Invalid token format");
            }

            Long userId = Long.parseLong(parts[0]);
            String username = parts[1];
            String email = parts[2];

            Set<String> permissions = new HashSet<>();
            Set<String> roles = new HashSet<>();

            if (parts.length > 3 && !parts[3].isEmpty()) {
                permissions = Set.of(parts[3].split(","));
            }

            if (parts.length > 4 && !parts[4].isEmpty()) {
                roles = Set.of(parts[4].split(","));
            }

            return UserAuthenticationDetails.builder()
                    .userId(userId)
                    .username(username)
                    .email(email)
                    .permissions(permissions)
                    .roles(roles)
                    .active(true)
                    .metadata("Parsed from simple token")
                    .build();

        } catch (NumberFormatException e) {
            throw new AuthenticationException("Invalid user ID in token", e);
        } catch (IllegalArgumentException e) {
            throw new AuthenticationException("Failed to decode token", e);
        }
    }
}
