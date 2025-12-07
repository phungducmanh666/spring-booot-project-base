package com.datn.servicesv2.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * DTO representing user authentication details.
 * Contains user information and permissions/roles.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAuthenticationDetails {

    /**
     * User ID
     */
    private Long userId;

    /**
     * Username
     */
    private String username;

    /**
     * User email
     */
    private String email;

    /**
     * User's permissions/authorities
     */
    private Set<String> permissions;

    /**
     * User's roles
     */
    private Set<String> roles;

    /**
     * Additional metadata (optional)
     */
    private String metadata;

    /**
     * Whether the user is active
     */
    private boolean active;
}
