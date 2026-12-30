package com.david.ecommerce.application.service.security;

import com.david.ecommerce.domain.model.security.AuthTokens;
import com.david.ecommerce.domain.model.users.Role;
import com.david.ecommerce.domain.model.users.Users;
import com.david.ecommerce.domain.ports.in.cart.CartUseCase;
import com.david.ecommerce.domain.ports.in.security.SessionUseCase;
import com.david.ecommerce.domain.ports.out.users.UsersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String DUMMY_HASH = "dummy-hash";

    @Mock
    private UsersRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private SessionUseCase sessionService;

    @Mock
    private CartUseCase cartService;

    private AuthService service;

    @BeforeEach
    void setUp() {
        when(passwordEncoder.encode(anyString())).thenReturn(DUMMY_HASH);
        service = new AuthService(userRepository, passwordEncoder, sessionService, cartService);
    }

    @Test
    void register_ok() {
        String email = "email@email.com";
        String password = "password";

        when(userRepository.findUserByEmail(email))
            .thenReturn(Optional.empty());

        when(passwordEncoder.encode(password))
            .thenReturn("encoded");

        assertDoesNotThrow(() -> service.register(email, password, "Nombre", "Apellido"));

        verify(userRepository).findUserByEmail(email);
        verify(passwordEncoder).encode(password);
        verify(userRepository).createUser(any(Users.class));
        verify(cartService).createCart(any(UUID.class));
    }

    @Test
    void adminExists_checksAdminRole() {
        when(userRepository.existsByRole(Role.ADMIN)).thenReturn(true);

        assertTrue(service.adminExists());
    }

    @Test
    void createUserIfMissing_newEmail_createsUserWithRoleAndCart() {
        String email = "admin@email.com";

        when(userRepository.findUserByEmail(email)).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password")).thenReturn("encoded");

        service.createUserIfMissing(email, "password", Role.ADMIN, "Admin", "Admin");

        ArgumentCaptor<Users> captor = ArgumentCaptor.forClass(Users.class);
        verify(userRepository).createUser(captor.capture());
        assertEquals(Role.ADMIN, captor.getValue().getRole());
        assertEquals("encoded", captor.getValue().getPasswordHash());
        verify(cartService).createCart(captor.getValue().getId());
    }

    @Test
    void createUserIfMissing_existingEmail_doesNothing() {
        String email = "admin@email.com";

        when(userRepository.findUserByEmail(email)).thenReturn(Optional.of(new Users()));

        service.createUserIfMissing(email, "password", Role.ADMIN, "Admin", "Admin");

        verify(userRepository, never()).createUser(any(Users.class));
        verify(cartService, never()).createCart(any(UUID.class));
    }

    @Test
    void register_emailExists_error() {
        String email = "email@email.com";
        String password = "password";

        Users user = new Users();

        when(userRepository.findUserByEmail(email))
            .thenReturn(Optional.of(user));

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.register(email, password, "Nombre", "Apellido")
        );

        assertEquals(
            "Email already in use",
            exception.getMessage()
        );

        verify(userRepository).findUserByEmail(email);
        verify(userRepository, never()).createUser(any());
        verify(cartService, never()).createCart(any());
    }

    @Test
    void login_ok() {
        String email = "email@email.com";
        String password = "password";

        Users user = new Users();
        user.setEmail(email);
        user.setPasswordHash("encoded");
        user.setActive(true);

        when(userRepository.findUserByEmail(email))
            .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
            password,
            user.getPasswordHash()
        )).thenReturn(true);

        AuthTokens tokens = new AuthTokens("jwt-token", "refresh-token");
        when(sessionService.open(user)).thenReturn(tokens);

        assertEquals(tokens, service.login(email, password));

        verify(userRepository).findUserByEmail(email);
        verify(passwordEncoder).matches(
            password,
            user.getPasswordHash()
        );
        verify(sessionService).open(user);
    }

    @Test
    void login_userNotFound_error() {
        String email = "email@email.com";
        String password = "password";

        when(userRepository.findUserByEmail(email))
            .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.login(email, password)
        );

        assertEquals(
            "Invalid credentials",
            exception.getMessage()
        );

        verify(userRepository).findUserByEmail(email);
        verify(passwordEncoder).matches(password, DUMMY_HASH);
        verify(sessionService, never()).open(any());
    }

    @Test
    void login_inactiveUser_error() {
        String email = "email@email.com";
        String password = "password";

        Users user = new Users();
        user.setEmail(email);
        user.setPasswordHash("encoded");
        user.setActive(false);

        when(userRepository.findUserByEmail(email)).thenReturn(Optional.of(user));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.login(email, password));

        assertEquals("Invalid credentials", exception.getMessage());
        verify(passwordEncoder).matches(password, DUMMY_HASH);
        verify(sessionService, never()).open(any());
    }

    @Test
    void login_badPassword_error() {
        String email = "email@email.com";
        String password = "password";

        Users user = new Users();
        user.setPasswordHash("encoded");
        user.setActive(true);

        when(userRepository.findUserByEmail(email))
            .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
            password,
            user.getPasswordHash()
        )).thenReturn(false);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.login(email, password)
        );

        assertEquals(
            "Invalid credentials",
            exception.getMessage()
        );

        verify(userRepository).findUserByEmail(email);
        verify(passwordEncoder).matches(
            password,
            user.getPasswordHash()
        );
        verify(sessionService, never()).open(any());
    }
}
