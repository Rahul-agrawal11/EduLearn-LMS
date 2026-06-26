package com.edulearn.authservice.service;

import com.edulearn.authservice.dto.request.ChangePasswordRequest;
import com.edulearn.authservice.dto.request.LoginRequest;
import com.edulearn.authservice.dto.request.RegisterRequest;
import com.edulearn.authservice.dto.request.UpdateProfileRequest;
import com.edulearn.authservice.dto.response.AuthResponse;
import com.edulearn.authservice.dto.response.UserResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    UserResponse getProfile(String email);

    UserResponse updateProfile(String email, UpdateProfileRequest request);

    void deleteAccount(String email);

    AuthResponse refreshToken(String token);

    String changePassword(String email, ChangePasswordRequest request);
}
