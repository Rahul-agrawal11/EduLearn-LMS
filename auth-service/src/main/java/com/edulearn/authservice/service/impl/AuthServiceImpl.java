package com.edulearn.authservice.service.impl;

import com.edulearn.authservice.dto.request.ChangePasswordRequest;
import com.edulearn.authservice.dto.request.LoginRequest;
import com.edulearn.authservice.dto.request.RegisterRequest;
import com.edulearn.authservice.dto.request.UpdateProfileRequest;
import com.edulearn.authservice.dto.response.AuthResponse;
import com.edulearn.authservice.dto.response.UserResponse;
import com.edulearn.authservice.entity.Provider;
import com.edulearn.authservice.entity.Role;
import com.edulearn.authservice.entity.User;
import com.edulearn.authservice.exception.custom.EmailAlreadyExistsException;
import com.edulearn.authservice.exception.custom.PasswordMismatchException;
import com.edulearn.authservice.exception.custom.UserNotFoundException;
import com.edulearn.authservice.repository.UserRepository;
import com.edulearn.authservice.security.JwtService;
import com.edulearn.authservice.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {

        if (repository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("Email already registered!!!");
        }

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        if (request.getMobile() != null) {
            user.setMobile(request.getMobile());
        }
        user.setRole(Role.STUDENT);
        user.setProvider(Provider.LOCAL);
        User savedUser = repository.save(user);

        String token = jwtService.generateToken(savedUser.getEmail(), savedUser.getRole().name(), savedUser.getUserId());

        return AuthResponse.builder()
                .role(savedUser.getRole().name())
                .userId(savedUser.getUserId())
                .fullName(savedUser.getFullName())
                .token(token)
                .email(savedUser.getEmail())
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(), request.getPassword()
                ));
        User user = repository.findByEmail(request.getEmail()).orElseThrow(() -> new UserNotFoundException("User not found!!!"));

        String token = jwtService.generateToken(user.getEmail(), user.getRole().name(), user.getUserId());

        return AuthResponse.builder()
                .role(user.getRole().name())
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .token(token)
                .email(user.getEmail())
                .build();
    }

    @Override
    public UserResponse getProfile(String email) {

        User user = repository.findByEmail(email).orElseThrow(() -> new UserNotFoundException("User not found!!!"));

        return UserResponse.builder()
                .userId(user.getUserId())
                .bio(user.getBio())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .mobile(user.getMobile())
                .createdAt(user.getCreatedAt())
                .isActive(user.getIsActive())
                .profilePicUrl(user.getProfilePicUrl())
                .build();
    }

    @Override
    @Transactional
    public UserResponse updateProfile(String email, UpdateProfileRequest request) {

        User user = repository.findByEmail(email).orElseThrow(() -> new UserNotFoundException("User not found!!!"));

        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }

        if (request.getProfilePicUrl() != null) {
            user.setProfilePicUrl(request.getProfilePicUrl());
        }

        if (request.getMobile() != null) {
            user.setMobile(request.getMobile());
        }

        if(request.getBio() != null) {
            user.setBio(request.getBio());
        }

        User updatedUser = repository.save(user);

        return UserResponse.builder()
                .userId(updatedUser.getUserId())
                .bio(updatedUser.getBio())
                .fullName(updatedUser.getFullName())
                .email(updatedUser.getEmail())
                .role(updatedUser.getRole().name())
                .mobile(updatedUser.getMobile())
                .createdAt(updatedUser.getCreatedAt())
                .isActive(updatedUser.getIsActive())
                .profilePicUrl(updatedUser.getProfilePicUrl())
                .build();
    }

    @Override
    @Transactional
    public void deleteAccount(String email) {
        User user = repository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found!!!"));

        user.setIsActive(false);
        repository.save(user);
    }

    @Override
    public AuthResponse refreshToken(String token) {
        String email = jwtService.extractEmail(token);

        User user = repository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found!!!"));

        if(!user.getIsActive()) {
            throw new DisabledException("Account is disabled!!!");
        }

        String role = jwtService.extractRole(token);

        Long userId = jwtService.extractUserId(token);

        String newToken = jwtService.generateToken(email, role, userId);

        return AuthResponse.builder()
                .role(user.getRole().name())
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .token(newToken)
                .email(user.getEmail())
                .build();
    }

    @Override
    @Transactional
    public String changePassword(String email, ChangePasswordRequest request) {

        User user = repository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found!!!"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new PasswordMismatchException("Wrong password!!!");
        }

        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new PasswordMismatchException("Password is not matched!!!");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        repository.save(user);

        return "Password changed successfully!!!";
    }
}