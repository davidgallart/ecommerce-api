package com.david.ecommerce.infrastructure.persistence.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityBeansTest {

    private final PasswordEncoder encoder = new SecurityBeans().passwordEncoder();

    @Test
    void passwordEncoder_usesArgon2id() {
        String hash = encoder.encode("password123");

        assertTrue(hash.startsWith("$argon2id$"));
        assertTrue(hash.length() <= 255);
    }

    @Test
    void passwordEncoder_matchesOnlyTheOriginalPassword() {
        String hash = encoder.encode("password123");

        assertTrue(encoder.matches("password123", hash));
        assertFalse(encoder.matches("password124", hash));
    }

    @Test
    void passwordEncoder_usesRandomSalt() {
        assertNotEquals(encoder.encode("password123"), encoder.encode("password123"));
    }

    @Test
    void passwordEncoder_usesWholePasswordBeyond72Bytes() {
        String base = "a".repeat(80);
        String hash = encoder.encode(base + "X");

        assertFalse(encoder.matches(base + "Y", hash));
    }
}
