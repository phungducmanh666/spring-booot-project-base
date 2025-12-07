package com.datn.servicesv2.controller;

import com.datn.servicesv2.dto.ApiResponse;
import com.datn.servicesv2.security.UserAuthenticationDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Demo controller to test authentication strategies.
 * Provides endpoints to verify authentication and authorization.
 */
@Slf4j
@RestController
@RequestMapping("/api/demo")
@Tag(name = "Demo", description = "Demo endpoints for testing authentication")
public class DemoController {

    @GetMapping("/public")
    @Operation(summary = "Public endpoint", description = "Accessible without authentication")
    public ResponseEntity<ApiResponse<Map<String, Object>>> publicEndpoint() {
        Map<String, Object> data = new HashMap<>();
        data.put("message", "This is a public endpoint");
        data.put("authenticated", false);
        return ResponseEntity.ok(ApiResponse.success(data, "Public endpoint accessed"));
    }

    @GetMapping("/authenticated")
    @Operation(summary = "Authenticated endpoint", description = "Requires authentication via header or token", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<Map<String, Object>>> authenticatedEndpoint(
            @Parameter(hidden = true) Authentication authentication) {

        Map<String, Object> data = new HashMap<>();
        data.put("message", "Successfully authenticated");
        data.put("authenticated", true);

        if (authentication != null) {
            Object principal = authentication.getPrincipal();

            if (principal instanceof UserAuthenticationDetails userDetails) {
                data.put("userId", userDetails.getUserId());
                data.put("username", userDetails.getUsername());
                data.put("email", userDetails.getEmail());
                data.put("permissions", userDetails.getPermissions());
                data.put("roles", userDetails.getRoles());
            }

            data.put("authorities", authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList()));
        }

        return ResponseEntity.ok(ApiResponse.success(data, "Authentication successful"));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin only endpoint", description = "Requires ADMIN role", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<Map<String, Object>>> adminEndpoint(
            @Parameter(hidden = true) Authentication authentication) {

        Map<String, Object> data = new HashMap<>();
        data.put("message", "Welcome, Admin!");
        data.put("authenticated", true);
        data.put("role", "ADMIN");

        if (authentication != null && authentication.getPrincipal() instanceof UserAuthenticationDetails userDetails) {
            data.put("username", userDetails.getUsername());
        }

        return ResponseEntity.ok(ApiResponse.success(data, "Admin access granted"));
    }

    @GetMapping("/read")
    @PreAuthorize("hasAuthority('PERMISSION_READ')")
    @Operation(summary = "Read permission endpoint", description = "Requires READ permission", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<Map<String, Object>>> readEndpoint(
            @Parameter(hidden = true) Authentication authentication) {

        Map<String, Object> data = new HashMap<>();
        data.put("message", "You have READ permission");
        data.put("permission", "READ");

        if (authentication != null && authentication.getPrincipal() instanceof UserAuthenticationDetails userDetails) {
            data.put("username", userDetails.getUsername());
            data.put("allPermissions", userDetails.getPermissions());
        }

        return ResponseEntity.ok(ApiResponse.success(data, "READ permission verified"));
    }

    @GetMapping("/write")
    @PreAuthorize("hasAuthority('PERMISSION_WRITE')")
    @Operation(summary = "Write permission endpoint", description = "Requires WRITE permission", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<Map<String, Object>>> writeEndpoint(
            @Parameter(hidden = true) Authentication authentication) {

        Map<String, Object> data = new HashMap<>();
        data.put("message", "You have WRITE permission");
        data.put("permission", "WRITE");

        if (authentication != null && authentication.getPrincipal() instanceof UserAuthenticationDetails userDetails) {
            data.put("username", userDetails.getUsername());
            data.put("allPermissions", userDetails.getPermissions());
        }

        return ResponseEntity.ok(ApiResponse.success(data, "WRITE permission verified"));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user info", description = "Returns information about the authenticated user", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCurrentUser(
            @Parameter(hidden = true) Authentication authentication) {

        Map<String, Object> data = new HashMap<>();
        Object principal = authentication.getPrincipal();

        if (principal instanceof UserAuthenticationDetails userDetails) {
            data.put("userId", userDetails.getUserId());
            data.put("username", userDetails.getUsername());
            data.put("email", userDetails.getEmail());
            data.put("permissions", userDetails.getPermissions());
            data.put("roles", userDetails.getRoles());
            data.put("active", userDetails.isActive());
            data.put("metadata", userDetails.getMetadata());
        } else {
            data.put("principal", principal.toString());
        }

        data.put("authorities", authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList()));

        return ResponseEntity.ok(ApiResponse.success(data, "User information retrieved"));
    }
}
