package com.ailayout.auth_service.Repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ailayout.auth_service.token.RefreshToken;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);
        List<RefreshToken> findAllByUserIdAndRevokedAtIsNull(UUID userId);

}