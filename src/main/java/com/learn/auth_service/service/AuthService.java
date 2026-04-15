package com.learn.auth_service.service;

import com.learn.auth_service.dao.AuthDao;
import com.learn.auth_service.model.*;
import com.learn.auth_service.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private AuthDao authDao;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @org.springframework.beans.factory.annotation.Value("${admin.registration.code}")
    private String adminRegistrationCode;

    public ResponseEntity<ApiResponse<String>> register(RegisterRequest request) {
        // If registering as ADMIN, validate the 4-digit admin code
        if (request.getRole() == Role.ADMIN) {
            if (request.getAdminCode() == null || !request.getAdminCode().equals(adminRegistrationCode)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ApiResponse<>("Invalid admin registration code", null));
            }
        }

        if (authDao.existsByUsername(request.getUsername())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiResponse<>("Username already taken", null));
        }
        if (authDao.existsByEmail(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ApiResponse<>("Email already registered", null));
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();

        authDao.save(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>("User registered successfully", null));
    }

    public ResponseEntity<ApiResponse<AuthResponse>> login(LoginRequest request) {
        User user = authDao.findByUsername(request.getUsername()).orElse(null);

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse<>("Invalid username or password", null));
        }

        String accessToken  = jwtUtil.generateAccessToken(user.getUsername(), user.getRole().name());
        String refreshToken = jwtUtil.generateRefreshToken(user.getUsername());

        AuthResponse authResponse = AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();

        return ResponseEntity.ok(new ApiResponse<>("Login successful", authResponse));
    }

    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(String bearerToken) {
        String token = bearerToken.startsWith("Bearer ") ? bearerToken.substring(7) : bearerToken;

        if (!jwtUtil.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse<>("Invalid or expired refresh token", null));
        }

        String username = jwtUtil.extractUsername(token);
        User user = authDao.findByUsername(username).orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse<>("User not found", null));
        }

        String newAccessToken  = jwtUtil.generateAccessToken(user.getUsername(), user.getRole().name());
        String newRefreshToken = jwtUtil.generateRefreshToken(user.getUsername());

        AuthResponse authResponse = AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();

        return ResponseEntity.ok(new ApiResponse<>("Token refreshed", authResponse));
    }

    public ResponseEntity<ApiResponse<String>> validateToken(String bearerToken) {
        String token = bearerToken.startsWith("Bearer ") ? bearerToken.substring(7) : bearerToken;

        if (!jwtUtil.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse<>("Invalid or expired token", null));
        }

        String username = jwtUtil.extractUsername(token);
        return ResponseEntity.ok(new ApiResponse<>("Token valid. User: " + username, null));
    }

    public ResponseEntity<ApiResponse<String>> logout(String token) {
        // Stateless JWT: just acknowledge. Add Redis token blacklist for production.
        return ResponseEntity.ok(new ApiResponse<>("Logged out successfully", null));
    }
}
