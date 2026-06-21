package com.david.ecommerce.application.service.users;

import com.david.ecommerce.domain.model.users.Role;
import com.david.ecommerce.domain.model.users.Users;
import com.david.ecommerce.domain.ports.out.users.UsersRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsersServiceTest {

    @Mock
    private UsersRepository repository;

    @InjectMocks
    private UsersService service;

    @Test
    void findAllUsers_ok() {
        Users user = new Users(
            UUID.randomUUID(),
            "email@email.com",
            "password",
            Role.CUSTOMER,
            "Nombre",
            "Apellido",
            Instant.now()
        );

        when(repository.findAllUsers()).thenReturn(List.of(user));

        List<Users> result = service.findAllUsers();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(user, result.getFirst());

        verify(repository).findAllUsers();
    }

    @Test
    void findUserById_ok() {
        UUID id = UUID.randomUUID();

        Users user = new Users(
            id,
            "email@email.com",
            "password",
            Role.CUSTOMER,
            "Nombre",
            "Apellido",
            Instant.now()
        );

        when(repository.findUserById(id)).thenReturn(Optional.of(user));

        Users result = service.findUserById(id);

        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("email@email.com", result.getEmail());

        verify(repository).findUserById(id);
    }

    @Test
    void findUserById_error() {
        UUID id = UUID.randomUUID();

        when(repository.findUserById(id)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.findUserById(id)
        );

        assertEquals("User with id " + id + " not found", exception.getMessage());

        verify(repository).findUserById(id);
    }

    @Test
    void updateUser_ok() {
        UUID id = UUID.randomUUID();

        Users user = new Users(
            id,
            "email@email.com",
            "password",
            Role.CUSTOMER,
            "Nombre",
            "Apellido",
            Instant.now()
        );

        when(repository.updateUser(id, user)).thenReturn(1);

        assertDoesNotThrow(() -> service.updateUser(id, user));

        verify(repository).updateUser(id, user);
    }

    @Test
    void updateUser_error() {
        UUID id = UUID.randomUUID();

        Users user = new Users(
            id,
            "email@email.com",
            "password",
            Role.CUSTOMER,
            "Nombre",
            "Apellido",
            Instant.now()
        );

        when(repository.updateUser(id, user)).thenReturn(0);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.updateUser(id, user)
        );

        assertEquals("User with id " + id + " not found", exception.getMessage());

        verify(repository).updateUser(id, user);
    }

    @Test
    void deleteUser_ok() {
        UUID id = UUID.randomUUID();

        assertDoesNotThrow(() -> service.deleteUser(id));

        verify(repository).deleteUser(id);
    }

    @Test
    void deleteUser_error() {
        UUID id = UUID.randomUUID();

        doThrow(new RuntimeException()).when(repository).deleteUser(id);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.deleteUser(id)
        );

        assertEquals("User with id " + id + " not found", exception.getMessage());

        verify(repository).deleteUser(id);
    }
}
