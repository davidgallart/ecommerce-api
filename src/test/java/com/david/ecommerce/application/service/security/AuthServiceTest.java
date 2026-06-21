package com.david.ecommerce.application.service.security;

import com.david.ecommerce.domain.ports.in.cart.CartUseCase;
import com.david.ecommerce.infrastructure.controller.users.request.LoginRequest;
import com.david.ecommerce.infrastructure.controller.users.request.RegisterRequest;
import com.david.ecommerce.infrastructure.controller.users.response.AuthResponse;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.users.UsersEntity;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.users.UsersJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsersJpaRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private CartUseCase cartService;

    @InjectMocks
    private AuthService service;

    @Test
    void register_ok() {
        RegisterRequest request = new RegisterRequest(
            "email@email.com",
            "password",
            "Nombre",
            "Apellido"
        );

        when(userRepository.findByEmail(request.email))
            .thenReturn(Optional.empty());

        when(passwordEncoder.encode(request.password))
            .thenReturn("encoded");

        assertDoesNotThrow(() -> service.register(request));

        verify(userRepository).findByEmail(request.email);
        verify(passwordEncoder).encode(request.password);
        verify(userRepository).save(any(UsersEntity.class));
        verify(cartService).createCart(any(UUID.class));
    }

    @Test
    void register_emailExists_error() {
        RegisterRequest request = new RegisterRequest(
            "email@email.com",
            "password",
            "Nombre",
            "Apellido"
        );

        UsersEntity user = new UsersEntity();

        when(userRepository.findByEmail(request.email))
            .thenReturn(Optional.of(user));

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.register(request)
        );

        assertEquals(
            "Email already in use",
            exception.getMessage()
        );

        verify(userRepository).findByEmail(request.email);
        verify(userRepository, never()).save(any());
        verify(cartService, never()).createCart(any());
    }

    @Test
    void login_ok() {
        LoginRequest request = new LoginRequest(
            "email@email.com",
            "password"
        );

        UsersEntity user = new UsersEntity();
        user.setEmail(request.email);
        user.setPasswordHash("encoded");

        when(userRepository.findByEmail(request.email))
            .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
            request.password,
            user.getPasswordHash()
        )).thenReturn(true);

        when(jwtService.generateToken(user))
            .thenReturn("jwt-token");

        AuthResponse result = service.login(request);

        assertNotNull(result);
        assertEquals("jwt-token", result.getAccessToken());

        verify(userRepository).findByEmail(request.email);
        verify(passwordEncoder).matches(
            request.password,
            user.getPasswordHash()
        );
        verify(jwtService).generateToken(user);
    }

    @Test
    void login_userNotFound_error() {
        LoginRequest request = new LoginRequest(
            "email@email.com",
            "password"
        );

        when(userRepository.findByEmail(request.email))
            .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.login(request)
        );

        assertEquals(
            "Invalid credentials",
            exception.getMessage()
        );

        verify(userRepository).findByEmail(request.email);
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void login_badPassword_error() {
        LoginRequest request = new LoginRequest(
            "email@email.com",
            "password"
        );

        UsersEntity user = new UsersEntity();
        user.setPasswordHash("encoded");

        when(userRepository.findByEmail(request.email))
            .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
            request.password,
            user.getPasswordHash()
        )).thenReturn(false);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.login(request)
        );

        assertEquals(
            "Invalid credentials",
            exception.getMessage()
        );

        verify(userRepository).findByEmail(request.email);
        verify(passwordEncoder).matches(
            request.password,
            user.getPasswordHash()
        );
        verify(jwtService, never()).generateToken(any());
    }
}
