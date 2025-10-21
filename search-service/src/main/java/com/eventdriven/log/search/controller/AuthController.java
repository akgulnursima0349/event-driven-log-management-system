package com.eventdriven.log.search.controller;

import com.eventdriven.log.common.dto.ApiResponse;
import com.eventdriven.log.common.dto.AuthRequest;
import com.eventdriven.log.common.dto.AuthResponse;
import com.eventdriven.log.search.model.User;
import com.eventdriven.log.search.security.JwtUtil;
import com.eventdriven.log.search.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Kimlik doğrulama controller
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody AuthRequest request) {
        log.info("Login attempt for user: {}", request.getUsername());

        User user = userService.authenticate(request.getUsername(), request.getPassword());
        String token = jwtUtil.generateToken(user.getUsername());

        AuthResponse authResponse = AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .username(user.getUsername())
                .expiresIn(jwtExpiration / 1000) // saniye cinsinden
                .build();

        return ResponseEntity.ok(ApiResponse.success("Login successful", authResponse));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody AuthRequest request) {
        log.info("Registration attempt for user: {}", request.getUsername());

        // Email için basit bir değer kullan (gerçek uygulamada istek parametresi olmalı)
        String email = request.getUsername() + "@example.com";
        
        User user = userService.register(request.getUsername(), request.getPassword(), email);
        String token = jwtUtil.generateToken(user.getUsername());

        AuthResponse authResponse = AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .username(user.getUsername())
                .expiresIn(jwtExpiration / 1000)
                .build();

        return ResponseEntity.ok(ApiResponse.success("Registration successful", authResponse));
    }
}


