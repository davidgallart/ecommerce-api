package com.david.ecommerce.infrastructure.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MetricsAuthenticationProviderTest {

    private final MetricsAuthenticationProvider provider =
        new MetricsAuthenticationProvider(new MetricsProperties("metrics", "secret"));

    @Test
    void authenticate_validCredentials_returnsMetricsAuthority() {
        Authentication result = provider.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated("metrics", "secret"));

        assertTrue(result.isAuthenticated());
        assertEquals("metrics", result.getName());
        assertEquals("METRICS", result.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    void authenticate_wrongPassword_throws() {
        assertThrows(BadCredentialsException.class, () -> provider.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated("metrics", "wrong")));
    }

    @Test
    void authenticate_wrongUser_throws() {
        assertThrows(BadCredentialsException.class, () -> provider.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated("admin", "secret")));
    }

    @Test
    void authenticate_notConfigured_alwaysThrows() {
        MetricsAuthenticationProvider notConfigured =
            new MetricsAuthenticationProvider(new MetricsProperties("metrics", ""));

        assertThrows(BadCredentialsException.class, () -> notConfigured.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated("metrics", "")));
    }

    @Test
    void supports_onlyUsernamePasswordTokens() {
        assertTrue(provider.supports(UsernamePasswordAuthenticationToken.class));
        assertFalse(provider.supports(TestingAuthenticationToken.class));
    }
}
