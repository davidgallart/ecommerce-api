package com.david.ecommerce.domain.ports.out.security;

import com.david.ecommerce.domain.model.security.RefreshToken;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository {
    void save(RefreshToken token);

    Optional<RefreshToken> findByHashLockingUser(String tokenHash);

    int revoke(UUID id, Instant revokedAt);

    void deleteAllOfUser(UUID userId, Instant now);

    int deleteExpired(Instant now);
}
