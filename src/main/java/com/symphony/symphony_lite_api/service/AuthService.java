package com.symphony.symphony_lite_api.service;

import com.symphony.symphony_lite_api.config.JwtProperties;
import com.symphony.symphony_lite_api.dto.AuthResponse;
import com.symphony.symphony_lite_api.dto.LoginRequest;
import com.symphony.symphony_lite_api.dto.RegisterRequest;
import com.symphony.symphony_lite_api.dto.UserResponse;
import com.symphony.symphony_lite_api.exception.ConflictException;
import com.symphony.symphony_lite_api.exception.UnauthorizedException;
import com.symphony.symphony_lite_api.model.User;
import com.symphony.symphony_lite_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String TOKEN_TYPE = "Bearer";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;
    private final Clock clock;
    private final FailedLoginTracker failedLogins;

    public AuthResponse register(RegisterRequest request) {
        userRepository.findByEmail(request.email())
                .ifPresent(user -> {
                    throw new ConflictException("Email " + request.email() + " already exists");
                });

        userRepository.findByUsername(request.username())
                .ifPresent(user -> {
                    throw new ConflictException("Username " + request.username() + " already exists");
                });

        User user = userRepository.save(User.builder()
                .username(request.username())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .build());

        return tokenFor(user);
    }

    public AuthResponse login(LoginRequest request) {
        failedLogins.checkAllowed(request.email());
        User user = userRepository.findByEmail(request.email())
                .filter(candidate -> passwordEncoder.matches(request.password(), candidate.getPasswordHash()))
                .orElse(null);
        if (user == null) {
            failedLogins.recordFailure(request.email());
            throw new UnauthorizedException("Invalid email or password");
        }

        failedLogins.recordSuccess(request.email());
        return tokenFor(user);
    }

    private AuthResponse tokenFor(User user) {
        Instant issuedAt = clock.instant();
        Instant expiresAt = issuedAt.plus(jwtProperties.ttl());
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getId().toString())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
        return new AuthResponse(token, TOKEN_TYPE, expiresAt, UserResponse.from(user));
    }
}
