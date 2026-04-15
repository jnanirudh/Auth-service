package com.learn.auth_service.controller;

import com.learn.auth_service.model.ApiResponse;
import com.learn.auth_service.model.AuthResponse;
import com.learn.auth_service.model.LoginRequest;
import com.learn.auth_service.model.RegisterRequest;
import com.learn.auth_service.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> register(
            @Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @RequestHeader("Authorization") String refreshToken) {
        return authService.refreshToken(refreshToken);
    }

    @GetMapping("/validate")
    public ResponseEntity<ApiResponse<String>> validate(
            @RequestHeader("Authorization") String token) {
        return authService.validateToken(token);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(
            @RequestHeader("Authorization") String token) {
        return authService.logout(token);
    }
}