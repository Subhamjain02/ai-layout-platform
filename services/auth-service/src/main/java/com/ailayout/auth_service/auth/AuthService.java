package com.ailayout.auth_service.auth;

import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ailayout.auth_service.Repositories.RefreshTokenRepository;
import com.ailayout.auth_service.Repositories.RoleRepository;
import com.ailayout.auth_service.Repositories.UserRepository;
import com.ailayout.auth_service.dto.AuthResponse;
import com.ailayout.auth_service.dto.AuthResult;
import com.ailayout.auth_service.dto.LoginRequest;
import com.ailayout.auth_service.dto.RegisterRequest;
import com.ailayout.auth_service.security.JwtService;
import com.ailayout.auth_service.security.TokenHashUtil;
import com.ailayout.auth_service.token.RefreshToken;
import com.ailayout.auth_service.user.Roles;
import com.ailayout.auth_service.user.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

        private final UserRepository userRepository;
        private final RoleRepository roleRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtService jwtService;
        private final RefreshTokenRepository refreshTokenRepository;
        @Value("${jwt.refresh-token-expiration-days}")
        private long refreshTokenExpirationDays;

        @Transactional
        public AuthResult register(RegisterRequest request) {

                String email = request.email().trim().toLowerCase();

                if (userRepository.existsByEmailIgnoreCase(email)) {
                        throw new IllegalArgumentException(
                                        "Email already registered");
                }

                Roles designer = roleRepository
                                .findByName("DESIGNER")
                                .orElseThrow();

                OffsetDateTime now = OffsetDateTime.now();

                User user = new User();

                user.setId(UUID.randomUUID());
                user.setEmail(email);
                user.setPasswordHash(
                                passwordEncoder.encode(request.password()));
                user.setEnabled(true);
                user.setRoles(Set.of(designer));
                user.setCreatedAt(now);
                user.setUpdatedAt(now);

                userRepository.save(user);

                return new AuthResult(
                                new AuthResponse(
                                                jwtService.generateAccessToken(user),
                                                900),
                                createRefreshToken(user));
        }

        @Transactional(readOnly = true)
        public AuthResult login(LoginRequest request) {

                User user = userRepository
                                .findByEmailIgnoreCase(
                                                request.email().trim().toLowerCase())
                                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

                if (!passwordEncoder.matches(
                                request.password(),
                                user.getPasswordHash())) {
                        throw new BadCredentialsException(
                                        "Invalid credentials");
                }

                if (!user.getEnabled()) {
                        throw new BadCredentialsException(
                                        "User account is disabled");
                }

                return new AuthResult(
                                new AuthResponse(
                                                jwtService.generateAccessToken(user),
                                                900),
                                createRefreshToken(user));
        }

        private String createRefreshToken(User user) {

                String rawToken = generateSecureToken();

                OffsetDateTime now = OffsetDateTime.now();

                RefreshToken refreshToken = new RefreshToken();

                refreshToken.setId(UUID.randomUUID());
                refreshToken.setUser(user);
                refreshToken.setTokenHash(
                                TokenHashUtil.sha256(rawToken));
                refreshToken.setCreatedAt(now);
                refreshToken.setExpiresAt(
                                now.plusDays(refreshTokenExpirationDays));

                refreshTokenRepository.save(refreshToken);

                return rawToken;
        }

        private String generateSecureToken() {

                byte[] bytes = new byte[32];

                new java.security.SecureRandom().nextBytes(bytes);

                return java.util.Base64
                                .getUrlEncoder()
                                .withoutPadding()
                                .encodeToString(bytes);
        }

        @Transactional
        public AuthResult refresh(String rawToken) {

                String hash = TokenHashUtil.sha256(rawToken);

                RefreshToken token = refreshTokenRepository
                                .findByTokenHash(hash)
                                .orElseThrow(() -> new BadCredentialsException(
                                                "Invalid refresh token"));

                if (token.getRevokedAt() != null) {

                        revokeAllUserSessions(token.getUser());

                        throw new BadCredentialsException(
                                        "Refresh token reuse detected");
                }

                if (token.getExpiresAt().isBefore(
                                OffsetDateTime.now())) {

                        throw new BadCredentialsException(
                                        "Refresh token expired");
                }

                token.setRevokedAt(
                                OffsetDateTime.now());

                refreshTokenRepository.save(token);

                User user = token.getUser();

                return new AuthResult(
                                new AuthResponse(
                                                jwtService.generateAccessToken(user),
                                                900),
                                createRefreshToken(user));
        }

        private void revokeAllUserSessions(User user) {

                OffsetDateTime now = OffsetDateTime.now();

                refreshTokenRepository
                                .findAllByUserIdAndRevokedAtIsNull(
                                                user.getId())
                                .forEach(token -> token.setRevokedAt(now));
        }

        @Transactional
        public void logout(String rawToken) {

                String hash = TokenHashUtil.sha256(rawToken);

                refreshTokenRepository
                                .findByTokenHash(hash)
                                .ifPresent(token -> {
                                        token.setRevokedAt(
                                                        OffsetDateTime.now());

                                        refreshTokenRepository.save(token);
                                });
        }
}
