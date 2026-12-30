package com.david.ecommerce.infrastructure.persistence.security;

import com.david.ecommerce.domain.model.security.RefreshToken;
import com.david.ecommerce.domain.ports.out.security.RefreshTokenRepository;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.security.RefreshTokenEntity;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.security.RefreshTokenJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class RefreshTokenRepositoryImpl implements RefreshTokenRepository {
    private final RefreshTokenJpaRepository repository;

    @Override
    public void save(RefreshToken token) {
        repository.save(new RefreshTokenEntity(token.id(), token.userId(), token.tokenHash(),
            token.sessionStartedAt(), token.expiresAt(), token.revokedAt(), token.createdAt()));
    }

    @Override
    public Optional<RefreshToken> findByHashLockingUser(String tokenHash) {
        return repository.findByHashLockingUser(tokenHash)
            .map(entity -> new RefreshToken(entity.getId(), entity.getUserId(), entity.getTokenHash(),
                entity.getSessionStartedAt(), entity.getExpiresAt(), entity.getRevokedAt(), entity.getCreatedAt()));
    }

    @Override
    public int revoke(UUID id, Instant revokedAt) {
        return repository.revoke(id, revokedAt);
    }

    @Override
    public void deleteAllOfUser(UUID userId, Instant now) {
        repository.deleteAllOfUser(userId, now);
    }

    @Override
    public int deleteExpired(Instant now) {
        return repository.deleteExpired(now);
    }
}
