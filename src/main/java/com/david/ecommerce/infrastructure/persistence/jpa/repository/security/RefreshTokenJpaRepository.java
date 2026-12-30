package com.david.ecommerce.infrastructure.persistence.jpa.repository.security;

import com.david.ecommerce.infrastructure.persistence.jpa.entity.security.RefreshTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenJpaRepository extends JpaRepository<RefreshTokenEntity, UUID> {
    String FIND_BY_HASH_LOCKING_USER = """
        SELECT t.*
        FROM refresh_tokens t
        JOIN users u ON u.id = t.user_id
        WHERE t.token_hash = :tokenHash
        FOR NO KEY UPDATE OF u
        """;

    @NativeQuery(FIND_BY_HASH_LOCKING_USER)
    Optional<RefreshTokenEntity> findByHashLockingUser(@Param("tokenHash") String tokenHash);

    @Modifying
    @Query("update RefreshTokenEntity t set t.revokedAt = :revokedAt where t.id = :id and t.revokedAt is null")
    int revoke(@Param("id") UUID id, @Param("revokedAt") Instant revokedAt);

    @Modifying
    @Query("delete from RefreshTokenEntity t where t.userId = :userId and t.expiresAt >= :now")
    void deleteAllOfUser(@Param("userId") UUID userId, @Param("now") Instant now);

    @Modifying
    @Query("delete from RefreshTokenEntity t where t.expiresAt < :now")
    int deleteExpired(@Param("now") Instant now);
}
