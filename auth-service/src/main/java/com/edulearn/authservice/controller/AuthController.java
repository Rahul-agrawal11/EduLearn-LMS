package com.edulearn.authservice.controller;

import com.edulearn.authservice.dto.request.ChangePasswordRequest;
import com.edulearn.authservice.dto.request.LoginRequest;
import com.edulearn.authservice.dto.request.RegisterRequest;
import com.edulearn.authservice.dto.request.UpdateProfileRequest;
import com.edulearn.authservice.dto.response.AuthResponse;
import com.edulearn.authservice.dto.response.UserResponse;
import com.edulearn.authservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService service;

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return service.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        return service.refreshToken(token);
    }

    @GetMapping("/profile")
    public UserResponse getProfile(Authentication authentication) {
        String email = authentication.getName();
        return service.getProfile(email);
    }

    @PutMapping("/profile")
    public UserResponse updateProfile(Authentication authentication, @Valid @RequestBody UpdateProfileRequest request) {
        String email = authentication.getName();
        return service.updateProfile(email, request);
    }

    @PutMapping("/password")
    public String changePassword(Authentication authentication, @Valid @RequestBody ChangePasswordRequest request) {
        String email = authentication.getName();
        return service.changePassword(email, request);
    }

    @DeleteMapping("/account")
    public void deleteAccount(Authentication authentication) {
        String email = authentication.getName();
        service.deleteAccount(email);
    }
}
