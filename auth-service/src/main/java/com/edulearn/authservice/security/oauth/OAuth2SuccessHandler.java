package com.edulearn.authservice.security.oauth;

import com.edulearn.authservice.entity.Provider;
import com.edulearn.authservice.entity.Role;
import com.edulearn.authservice.entity.User;
import com.edulearn.authservice.repository.UserRepository;
import com.edulearn.authservice.security.JwtService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;


@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository repository;
    private final JwtService service;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        String name = oAuth2User.getAttribute("name");

        String email = oAuth2User.getAttribute("email");

        if (!repository.existsByEmail(email)) {
            User newUser = User.builder()
                    .fullName(name)
                    .email(email)
                    .provider(Provider.GOOGLE)
                    .role(Role.STUDENT)
                    .build();

            repository.save(newUser);
        }

        User user = repository.findByEmail(email).get();

        String token = service.generateToken(email, user.getRole().name(), user.getUserId());

        final String redirectUrl = "http://localhost:3000/oauth-callback?token=" + token;

        response.sendRedirect(redirectUrl);
    }
}
