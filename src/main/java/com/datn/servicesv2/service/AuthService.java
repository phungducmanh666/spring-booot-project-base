package com.datn.servicesv2.service;

import com.datn.servicesv2.dto.LoginRequest;
import com.datn.servicesv2.dto.LoginResponse;

/**
 * Authentication service interface.
 */
public interface AuthService {

    /**
     * Authenticate user and generate token
     * 
     * @param request Login request with username/email and password
     * @return Login response with token and user info
     * @throws com.datn.servicesv2.exception.BaseException if authentication fails
     */
    LoginResponse login(LoginRequest request);
}
