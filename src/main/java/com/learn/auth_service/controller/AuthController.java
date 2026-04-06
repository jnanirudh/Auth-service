package com.example.authservice.controller;

import com.example.authservice.model.ApiResponse;
import com.example.authservice.model.AuthResponse;
import com.example.authservice.model.LoginRequest;
import com.example.authservice.model.RegisterRequest;
import com.example.authservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController                  // marks this class as a REST API controller
@RequestMapping("/auth")         // all endpoints in this class start with /auth
@RequiredArgsConstructor         // lombok generates the constructor for injection

public class AuthController {

    @Autowired
    AuthService authService;  // service does all the work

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