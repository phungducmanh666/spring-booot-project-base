package com.datn.servicesv2.controller;

import com.datn.servicesv2.dto.ApiResponse;
import com.datn.servicesv2.dto.LoginRequest;
import com.datn.servicesv2.dto.LoginResponse;
import com.datn.servicesv2.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Authentication controller.
 * Handles login and authentication-related endpoints.
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication endpoints")
public class AuthController {

    private final AuthService authService;

    /**
     * Login endpoint.
     * 
     * Error codes:
     * - AUTH_008: User not found
     * - AUTH_009: Invalid credentials (wrong password)
     * - AUTH_010: Account not activated
     * - AUTH_011: Account locked
     * 
     * @param request Login request with username/email and password
     * @return Login response with token and user info
     */
    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and generate access token. " +
            "Returns different error codes for each failure scenario: " +
            "AUTH_008 (user not found), AUTH_009 (invalid password), " +
            "AUTH_010 (account not activated), AUTH_011 (account locked)")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        log.info("Login request received for user: {}", request.getUsername());

        LoginResponse response = authService.login(request);

        return ResponseEntity.ok(ApiResponse.success(response, "Login successful"));
    }
}
