package com.datn.servicesv2.security.filter;

import com.datn.servicesv2.security.AuthenticationException;
import com.datn.servicesv2.security.AuthenticationStrategy;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;

/**
 * Security filter that uses multiple authentication strategies.
 * Iterates through registered strategies in priority order and
 * uses the first one that can handle the request.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MultiStrategyAuthenticationFilter extends OncePerRequestFilter {

    private final List<AuthenticationStrategy> authenticationStrategies;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        try {
            // Sort strategies by priority (lower number = higher priority)
            List<AuthenticationStrategy> sortedStrategies = authenticationStrategies.stream()
                    .sorted(Comparator.comparingInt(AuthenticationStrategy::getPriority))
                    .toList();

            log.debug("Processing authentication for request: {} {}",
                    request.getMethod(), request.getRequestURI());

            // Try each strategy in priority order
            for (AuthenticationStrategy strategy : sortedStrategies) {
                if (strategy.canAuthenticate(request)) {
                    log.debug("Using authentication strategy: {}", strategy.getStrategyName());

                    try {
                        Authentication authentication = strategy.authenticate(request);

                        if (authentication != null && authentication.isAuthenticated()) {
                            // Set authentication in security context
                            SecurityContextHolder.getContext().setAuthentication(authentication);

                            log.info("Successfully authenticated request using strategy: {}",
                                    strategy.getStrategyName());

                            // Authentication successful, continue with the request
                            filterChain.doFilter(request, response);
                            return;
                        }
                    } catch (AuthenticationException e) {
                        log.warn("Authentication failed with strategy {}: {}",
                                strategy.getStrategyName(), e.getMessage());

                        // Send standardized 401 Unauthorized response
                        sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED,
                                "AUTH_007", "Authentication failed", e.getMessage(),
                                request.getRequestURI(), request.getMethod());
                        return;
                    }
                }
            }

            // No strategy could authenticate the request
            log.debug("No authentication strategy could handle the request");

            // Continue without authentication (let Spring Security handle authorization)
            filterChain.doFilter(request, response);

        } catch (Exception e) {
            log.error("Unexpected error in authentication filter", e);

            // Send standardized 500 Internal Server Error
            sendErrorResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "SYS_001", "Internal server error", e.getMessage(),
                    request.getRequestURI(), request.getMethod());
        }
    }

    /**
     * Send standardized error response
     */
    private void sendErrorResponse(HttpServletResponse response, int status,
            String errorCode, String message, String details,
            String path, String method) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String jsonResponse = String.format(
                "{\"success\":false,\"timestamp\":\"%s\",\"error\":{\"code\":\"%s\",\"message\":\"%s\",\"details\":\"%s\",\"status\":%d,\"path\":\"%s\",\"method\":\"%s\"}}",
                java.time.LocalDateTime.now().toString(),
                errorCode,
                message,
                details != null ? details.replace("\"", "\\\"") : "",
                status,
                path,
                method);

        response.getWriter().write(jsonResponse);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Don't filter public endpoints
        String path = request.getRequestURI();

        return path.startsWith("/api/auth/") ||
                path.startsWith("/swagger-ui") ||
                path.startsWith("/api-docs") ||
                path.startsWith("/v3/api-docs") ||
                path.startsWith("/actuator");
    }
}
