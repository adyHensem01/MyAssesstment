package com.assessment.transactionapp.service.impl;

import com.assessment.transactionapp.dto.LoginRequest;
import com.assessment.transactionapp.dto.LoginResponse;
import com.assessment.transactionapp.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class AuthService {

    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.security.admin-username}")
    private String adminUsername;

    @Value("${app.security.admin-password-hash}")
    private String adminPasswordHash;

    public LoginResponse login(LoginRequest request) {
        boolean usernameMatches = adminUsername.equals(request.getUsername());
        boolean passwordMatches = passwordEncoder.matches(request.getPassword(), adminPasswordHash);

        if (!usernameMatches || !passwordMatches) {
            throw new BadCredentialsException("Invalid username or password");
        }

        String token = jwtUtil.generateToken(request.getUsername());

        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresInSeconds(jwtUtil.getExpirationSeconds())
                .build();
    }
}
