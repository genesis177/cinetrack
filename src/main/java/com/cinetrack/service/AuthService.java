package com.cinetrack.service;

import com.cinetrack.dto.AuthDto;
import com.cinetrack.dto.UserDto;
import com.cinetrack.entity.RefreshToken;
import com.cinetrack.entity.User;
import com.cinetrack.exception.ConflictException;
import com.cinetrack.exception.ResourceNotFoundException;
import com.cinetrack.exception.TokenRefreshException;
import com.cinetrack.repository.RefreshTokenRepository;
import com.cinetrack.repository.UserRepository;
import com.cinetrack.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    @Value("${jwt.refresh-expiration}")
    private long refreshTokenDurationMs;

    @Transactional
    public AuthDto.AuthResponse register(AuthDto.RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Username already taken");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already in use");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .displayName(
                        request.getDisplayName() != null
                                ? request.getDisplayName()
                                : request.getUsername()
                )
                .role(User.Role.USER)
                .build();

        user = userRepository.save(user);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String accessToken = tokenProvider.generateToken(authentication);
        RefreshToken refreshToken = createRefreshToken(user);

        return buildAuthResponse(accessToken, refreshToken.getToken(), user);
    }

    @Transactional
    public AuthDto.AuthResponse login(AuthDto.LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsernameOrEmail(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByUsernameOrEmail(request.getUsernameOrEmail())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User",
                                "usernameOrEmail",
                                request.getUsernameOrEmail()
                        )
                );

        String accessToken = tokenProvider.generateToken(authentication);
        RefreshToken refreshToken = createRefreshToken(user);

        return buildAuthResponse(accessToken, refreshToken.getToken(), user);
    }

    @Transactional
    public AuthDto.TokenResponse refreshToken(AuthDto.RefreshTokenRequest request) {

        return refreshTokenRepository.findByToken(request.getRefreshToken())
                .map(token -> {

                    if (token.isExpired()) {
                        refreshTokenRepository.delete(token);
                        throw new TokenRefreshException(
                                request.getRefreshToken(),
                                "Expired refresh token"
                        );
                    }

                    String newAccessToken =
                            tokenProvider.generateTokenFromUsername(
                                    token.getUser().getUsername()
                            );

                    return AuthDto.TokenResponse.builder()
                            .accessToken(newAccessToken)
                            .tokenType("Bearer")
                            .expiresIn(tokenProvider.getExpirationMs())
                            .build();
                })
                .orElseThrow(() ->
                        new TokenRefreshException(
                                request.getRefreshToken(),
                                "Refresh token not found"
                        )
                );
    }

    @Transactional
    public void logout(Long userId) {
        userRepository.findById(userId).ifPresent(user ->
                refreshTokenRepository.findByUser(user)
                        .ifPresent(refreshTokenRepository::delete)
        );
    }

    private RefreshToken createRefreshToken(User user) {

        refreshTokenRepository.findByUser(user)
                .ifPresent(refreshTokenRepository::delete);

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(refreshTokenDurationMs))
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    private AuthDto.AuthResponse buildAuthResponse(
            String accessToken,
            String refreshToken,
            User user
    ) {

        UserDto.UserSummary summary = UserDto.UserSummary.builder()
                .id(user.getId())
                .username(user.getUsername())
                .displayName(user.getDisplayName())
                .avatarUrl(user.getAvatarUrl())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build();

        return AuthDto.AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getExpirationMs())
                .user(summary)
                .build();
    }
}