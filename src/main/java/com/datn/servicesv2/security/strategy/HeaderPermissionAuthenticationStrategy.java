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

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Authentication strategy that reads permissions directly from HTTP headers.
 * This is useful for microservices architecture where an API Gateway
 * has already authenticated the user and passes permissions via headers.
 * 
 * Header names are configurable via AuthHeaderProperties and can be set
 * through environment variables or application.yml
 * 
 * Default headers:
 * - X-User-Id: User ID
 * - X-User-Name: Username
 * - X-User-Email: User email
 * - X-User-Permissions: Comma-separated list of permissions
 * - X-User-Roles: Comma-separated list of roles
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HeaderPermissionAuthenticationStrategy implements AuthenticationStrategy {

    private final AuthHeaderProperties headerProperties;

    @Override
    public boolean canAuthenticate(HttpServletRequest request) {
        // Check if header auth is enabled
        if (!headerProperties.isHeaderAuthEnabled()) {
            log.debug("Header-based authentication is disabled");
            return false;
        }

        // This strategy can authenticate if the user ID header is present
        String userId = request.getHeader(headerProperties.getUserId());
        boolean canAuth = userId != null && !userId.trim().isEmpty();

        if (canAuth) {
            log.debug("Header-based authentication detected for user ID: {} (header: {})",
                    userId, headerProperties.getUserId());
        }

        return canAuth;
    }

    @Override
    public Authentication authenticate(HttpServletRequest request) throws AuthenticationException {
        try {
            // Extract user information from headers using configured header names
            String userIdStr = request.getHeader(headerProperties.getUserId());
            String username = request.getHeader(headerProperties.getUsername());
            String email = request.getHeader(headerProperties.getUserEmail());
            String permissionsStr = request.getHeader(headerProperties.getPermissions());
            String rolesStr = request.getHeader(headerProperties.getRoles());

            log.debug("Reading authentication from headers: userId={}, username={}, email={}, permissions={}, roles={}",
                    headerProperties.getUserId(),
                    headerProperties.getUsername(),
                    headerProperties.getUserEmail(),
                    headerProperties.getPermissions(),
                    headerProperties.getRoles());

            // Validate required headers
            if (userIdStr == null || username == null) {
                throw new AuthenticationException(
                        String.format("Missing required authentication headers: %s or %s",
                                headerProperties.getUserId(),
                                headerProperties.getUsername()));
            }

            // Parse user ID
            Long userId;
            try {
                userId = Long.parseLong(userIdStr);
            } catch (NumberFormatException e) {
                throw new AuthenticationException("Invalid user ID format: " + userIdStr);
            }

            // Parse permissions
            Set<String> permissions = parseCommaSeparatedValues(permissionsStr);

            // Parse roles
            Set<String> roles = parseCommaSeparatedValues(rolesStr);

            // Create user details
            UserAuthenticationDetails userDetails = UserAuthenticationDetails.builder()
                    .userId(userId)
                    .username(username)
                    .email(email)
                    .permissions(permissions)
                    .roles(roles)
                    .active(true)
                    .build();

            // Combine permissions and roles into authorities
            Set<SimpleGrantedAuthority> authorities = new HashSet<>();

            // Add permissions with PERMISSION_ prefix
            permissions.forEach(perm -> authorities.add(new SimpleGrantedAuthority("PERMISSION_" + perm)));

            // Add roles with ROLE_ prefix (Spring Security convention)
            roles.forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role)));

            log.info("Successfully authenticated user '{}' via headers with {} permissions and {} roles",
                    username, permissions.size(), roles.size());

            // Create and return authentication token
            return new UsernamePasswordAuthenticationToken(
                    userDetails,
                    null,
                    authorities);

        } catch (AuthenticationException e) {
            log.error("Header authentication failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during header authentication", e);
            throw new AuthenticationException("Authentication failed", e);
        }
    }

    @Override
    public int getPriority() {
        // Higher priority (lower number) than token-based auth
        return 50;
    }

    @Override
    public String getStrategyName() {
        return "HeaderPermissionAuthentication";
    }

    /**
     * Parse comma-separated values from a string.
     * 
     * @param value Comma-separated string
     * @return Set of trimmed values, empty set if input is null/empty
     */
    private Set<String> parseCommaSeparatedValues(String value) {
        if (value == null || value.trim().isEmpty()) {
            return new HashSet<>();
        }

        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }
}
