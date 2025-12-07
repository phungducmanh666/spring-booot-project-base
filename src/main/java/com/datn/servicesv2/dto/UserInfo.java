package com.datn.servicesv2.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * User information DTO for responses.
 * Does not include sensitive information like password.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserInfo {

    private Long id;
    private String username;
    private String email;
    private String fullName;
    private Boolean active;
    private Boolean locked;
}
