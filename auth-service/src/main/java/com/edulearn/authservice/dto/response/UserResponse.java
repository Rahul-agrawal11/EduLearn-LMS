package com.edulearn.authservice.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private Long userId;
    private String fullName;
    private String email;
    private String role;
    private String mobile;
    private String bio;
    private String profilePicUrl;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
