package com.david.ecommerce.infrastructure.security;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

public class MetricsAuthenticationProvider implements AuthenticationProvider {

    private final MetricsProperties properties;

    public MetricsAuthenticationProvider(MetricsProperties properties) {
        this.properties = properties;
    }

    @Override
    public Authentication authenticate(Authentication authentication) {
        String username = authentication.getName();
        Object credentials = authentication.getCredentials();
        String password = credentials == null ? "" : credentials.toString();

        boolean validUser = matches(username, properties.username());
        boolean validPassword = matches(password, properties.password());
        if (!properties.isConfigured() || !validUser || !validPassword) {
            throw new BadCredentialsException("Invalid metrics credentials");
        }

        return UsernamePasswordAuthenticationToken.authenticated(
            username, null, List.of(new SimpleGrantedAuthority("METRICS")));
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }

    private static boolean matches(String given, String expected) {
        return MessageDigest.isEqual(
            String.valueOf(given).getBytes(StandardCharsets.UTF_8),
            String.valueOf(expected).getBytes(StandardCharsets.UTF_8));
    }
}
