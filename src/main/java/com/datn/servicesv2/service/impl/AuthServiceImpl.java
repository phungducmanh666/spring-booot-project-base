package com.datn.servicesv2.service.impl;

import com.datn.servicesv2.dto.*;
import com.datn.servicesv2.exception.BaseException;
import com.datn.servicesv2.model.User;
import com.datn.servicesv2.repository.UserRepository;
import com.datn.servicesv2.service.AuthService;
import com.datn.servicesv2.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Authentication service implementation.
 * Handles login with detailed error codes for each scenario.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtUtil jwtUtil;

        @Override
        public LoginResponse login(LoginRequest request) {
                log.info("Login attempt for user: {}", request.getUsername());

                // Step 1: Find user by username or email
                User user = userRepository.findByUsernameOrEmail(request.getUsername(), request.getUsername())
                                .orElseThrow(() -> {
                                        log.warn("User not found: {}", request.getUsername());
                                        return new BaseException(
                                                        ErrorCode.AUTH_USER_NOT_FOUND,
                                                        "User not found",
                                                        "No user found with username or email: "
                                                                        + request.getUsername());
                                });

                // Step 2: Validate password
                if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                        log.warn("Invalid password for user: {}", request.getUsername());
                        throw new BaseException(
                                        ErrorCode.AUTH_INVALID_CREDENTIALS,
                                        "Invalid credentials",
                                        "Password does not match");
                }

                // Step 3: Check if account is activated
                if (!user.getActive()) {
                        log.warn("Account not activated: {}", request.getUsername());
                        throw new BaseException(
                                        ErrorCode.AUTH_ACCOUNT_NOT_ACTIVATED,
                                        "Account not activated",
                                        "Please activate your account via email before logging in");
                }

                // Step 4: Check if account is locked
                if (user.getLocked()) {
                        log.warn("Account locked: {}", request.getUsername());
                        throw new BaseException(
                                        ErrorCode.AUTH_ACCOUNT_LOCKED,
                                        "Account locked",
                                        "Your account has been locked. Please contact support for assistance.");
                }

                // Step 5: Generate token
                String token = jwtUtil.generateToken(user);

                // Step 6: Build response
                UserInfo userInfo = UserInfo.builder()
                                .id(user.getId())
                                .username(user.getUsername())
                                .email(user.getEmail())
                                .fullName(user.getFullName())
                                .active(user.getActive())
                                .locked(user.getLocked())
                                .build();

                LoginResponse response = LoginResponse.builder()
                                .token(token)
                                .tokenType("Bearer")
                                .expiresIn(jwtUtil.getExpirationTime())
                                .user(userInfo)
                                .build();

                log.info("Login successful for user: {}", request.getUsername());

                return response;
        }
}
