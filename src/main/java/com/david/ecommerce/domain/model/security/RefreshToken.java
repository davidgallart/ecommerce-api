package com.david.ecommerce.domain.model.security;

import java.time.Instant;
import java.util.UUID;

public record RefreshToken(UUID id, UUID userId, String tokenHash, Instant sessionStartedAt, Instant expiresAt,
                           Instant revokedAt, Instant createdAt) {
}
