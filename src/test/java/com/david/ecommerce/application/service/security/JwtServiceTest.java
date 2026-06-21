package com.david.ecommerce.application.service.security;

import com.david.ecommerce.domain.model.users.Role;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.users.UsersEntity;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET =
        "1234567890123456789012345678901234567890123456789012345678901234";

    private final JwtService service =
        new JwtService(SECRET, 60);

    @Test
    void generateToken_ok() {
        UsersEntity user = new UsersEntity();
        user.setId(UUID.randomUUID());
        user.setEmail("email@email.com");
        user.setRole(Role.CUSTOMER);

        String token = service.generateToken(user);

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void isValid_ok() {
        UsersEntity user = new UsersEntity();
        user.setId(UUID.randomUUID());
        user.setEmail("email@email.com");
        user.setRole(Role.CUSTOMER);

        String token = service.generateToken(user);

        boolean result = service.isValid(token);

        assertTrue(result);
    }

    @Test
    void isValid_error() {
        boolean result = service.isValid("token-invalido");

        assertFalse(result);
    }

    @Test
    void extractUserId_ok() {
        UUID id = UUID.randomUUID();

        UsersEntity user = new UsersEntity();
        user.setId(id);
        user.setEmail("email@email.com");
        user.setRole(Role.CUSTOMER);

        String token = service.generateToken(user);

        UUID result = service.extractUserId(token);

        assertEquals(id, result);
    }

    @Test
    void generateAndValidate_ok() {
        UUID id = UUID.randomUUID();

        UsersEntity user = new UsersEntity();
        user.setId(id);
        user.setEmail("email@email.com");
        user.setRole(Role.CUSTOMER);

        String token = service.generateToken(user);

        assertTrue(service.isValid(token));
        assertEquals(id, service.extractUserId(token));
    }
}
