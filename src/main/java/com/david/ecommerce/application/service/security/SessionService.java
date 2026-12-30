package com.david.ecommerce.application.service.security;

import com.david.ecommerce.domain.exceptions.InvalidCredentialsException;
import com.david.ecommerce.domain.model.security.AuthTokens;
import com.david.ecommerce.domain.model.security.RefreshToken;
import com.david.ecommerce.domain.model.users.Role;
import com.david.ecommerce.domain.model.users.Users;
import com.david.ecommerce.domain.ports.in.security.SessionUseCase;
import com.david.ecommerce.domain.ports.out.security.RefreshTokenRepository;
import com.david.ecommerce.domain.ports.out.security.TokenGenerator;
import com.david.ecommerce.domain.ports.out.users.UsersRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
@Slf4j
public class SessionService implements SessionUseCase {
    private static final int TOKEN_BYTES = 32;
    private static final Duration REUSE_GRACE = Duration.ofSeconds(10);

    private final RefreshTokenRepository repository;
    private final UsersRepository usersRepository;
    private final TokenGenerator tokenGenerator;
    private final Duration tokenLifetime;
    private final Duration maxSessionDuration;
    private final Duration maxAdminSessionDuration;
    private final SecureRandom random = new SecureRandom();

    public SessionService(RefreshTokenRepository repository, UsersRepository usersRepository,
                          TokenGenerator tokenGenerator,
                          @Value("${app.security.refresh-token.exp-days}") long expirationDays,
                          @Value("${app.security.refresh-token.session-max-days}") long sessionMaxDays,
                          @Value("${app.security.refresh-token.admin-session-max-days}") long adminSessionMaxDays) {
        this.repository = repository;
        this.usersRepository = usersRepository;
        this.tokenGenerator = tokenGenerator;
        this.tokenLifetime = Duration.ofDays(expirationDays);
        this.maxSessionDuration = Duration.ofDays(sessionMaxDays);
        this.maxAdminSessionDuration = Duration.ofDays(adminSessionMaxDays);
    }

    @Override
    @Transactional
    public AuthTokens open(Users user) {
        return issueTokens(user, Instant.now());
    }

    // The exception must not undo closing the sessions when a used token comes back
    @Override
    @Transactional(noRollbackFor = InvalidCredentialsException.class)
    public AuthTokens renew(String refreshToken) {
        RefreshToken token = repository.findByHashLockingUser(hash(refreshToken))
            .orElseThrow(this::invalidToken);

        Instant now = Instant.now();
        if (!token.expiresAt().isAfter(now)) {
            throw invalidToken();
        }
        if (token.revokedAt() != null) {
            // Two tabs renewing at once also repeat a token, so a very recent use is not treated as theft
            if (token.revokedAt().plus(REUSE_GRACE).isBefore(now)) {
                repository.deleteAllOfUser(token.userId(), now);
                log.warn("Used refresh token of user {} sent again: all their sessions closed", token.userId());
            }
            throw invalidToken();
        }

        Users user = usersRepository.findActiveUserById(token.userId()).orElseThrow(this::invalidToken);
        if (!sessionEnd(user, token.sessionStartedAt()).isAfter(now) || repository.revoke(token.id(), now) == 0) {
            throw invalidToken();
        }
        return issueTokens(user, token.sessionStartedAt());
    }

    @Override
    @Transactional
    public void deleteExpired() {
        log.info("{} expired refresh tokens deleted", repository.deleteExpired(Instant.now()));
    }

    private AuthTokens issueTokens(Users user, Instant sessionStartedAt) {
        byte[] bytes = new byte[TOKEN_BYTES];
        random.nextBytes(bytes);
        String refreshToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        Instant now = Instant.now();
        Instant tokenEnd = now.plus(tokenLifetime);
        Instant sessionEnd = sessionEnd(user, sessionStartedAt);
        Instant expiresAt = tokenEnd.isBefore(sessionEnd) ? tokenEnd : sessionEnd;
        repository.save(new RefreshToken(UUID.randomUUID(), user.getId(), hash(refreshToken),
            sessionStartedAt, expiresAt, null, now));
        return new AuthTokens(tokenGenerator.generateToken(user), refreshToken);
    }

    private Instant sessionEnd(Users user, Instant sessionStartedAt) {
        return sessionStartedAt.plus(user.getRole() == Role.ADMIN ? maxAdminSessionDuration : maxSessionDuration);
    }

    private InvalidCredentialsException invalidToken() {
        return new InvalidCredentialsException("Invalid refresh token");
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
