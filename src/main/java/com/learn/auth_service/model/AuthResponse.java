package com.learn.auth_service.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String accessToken;   // short-lived JWT for API calls
    private String refreshToken;  // long-lived token to get a new access token
    private String username;
    private String role;
}
