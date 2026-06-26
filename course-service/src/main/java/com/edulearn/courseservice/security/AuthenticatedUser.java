package com.edulearn.courseservice.security;

import lombok.Getter;
import lombok.AllArgsConstructor;

@Getter
@AllArgsConstructor
public class AuthenticatedUser {

    private Long userId;
    private String email;
    private String role;
}
