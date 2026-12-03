package com.david.ecommerce.application.service.users;

import com.david.ecommerce.domain.exceptions.BusinessRuleViolationException;
import com.david.ecommerce.domain.exceptions.ConflictException;
import com.david.ecommerce.domain.exceptions.InvalidInputException;
import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.users.Role;
import com.david.ecommerce.domain.model.users.Users;
import com.david.ecommerce.domain.ports.out.users.UsersRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsersServiceTest {

    @Mock
    private UsersRepository repository;

    @InjectMocks
    private UsersService service;

    @Test
    void findAllUsers_ok_sortsByCreatedAtDescByDefault() {
        Users user = new Users();
        Pageable sanitized = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Users> page = new PageImpl<>(List.of(user), sanitized, 1);

        when(repository.findAllUsers(sanitized)).thenReturn(page);

        Page<Users> result = service.findAllUsers(PageRequest.of(0, 20));

        assertEquals(page, result);
    }

    @Test
    void findAllUsers_invalidSortField_fallsBackToCreatedAt() {
        Pageable sanitized = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "createdAt"));
        Page<Users> page = new PageImpl<>(List.of(), sanitized, 0);

        when(repository.findAllUsers(sanitized)).thenReturn(page);

        Page<Users> result = service.findAllUsers(PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "passwordHash")));

        assertEquals(page, result);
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
            Instant.now(),
            true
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

    private Users buildUser(UUID id, String email, Role role) {
        return new Users(id, email, "password", role, "Nombre", "Apellido", Instant.now(), true);
    }

    @Test
    void updateProfile_ok_returnsUpdatedUser() {
        UUID id = UUID.randomUUID();
        Users data = buildUser(null, "new@email.com", null);
        Users updated = buildUser(id, "new@email.com", Role.CUSTOMER);

        when(repository.findUserByEmail("new@email.com")).thenReturn(Optional.empty());
        when(repository.updateProfile(id, data)).thenReturn(1);
        when(repository.findUserById(id)).thenReturn(Optional.of(updated));

        Users result = service.updateProfile(id, data);

        assertEquals(updated, result);
        verify(repository).updateProfile(id, data);
        verify(repository, never()).updateUser(any(), any());
    }

    @Test
    void updateProfile_sameEmailAsBefore_ok() {
        UUID id = UUID.randomUUID();
        Users data = buildUser(null, "same@email.com", null);

        when(repository.findUserByEmail("same@email.com"))
            .thenReturn(Optional.of(buildUser(id, "same@email.com", Role.CUSTOMER)));
        when(repository.updateProfile(id, data)).thenReturn(1);
        when(repository.findUserById(id)).thenReturn(Optional.of(buildUser(id, "same@email.com", Role.CUSTOMER)));

        assertDoesNotThrow(() -> service.updateProfile(id, data));
    }

    @Test
    void updateProfile_emailUsedByAnotherUser_conflict() {
        UUID id = UUID.randomUUID();
        Users data = buildUser(null, "taken@email.com", null);

        when(repository.findUserByEmail("taken@email.com"))
            .thenReturn(Optional.of(buildUser(UUID.randomUUID(), "taken@email.com", Role.CUSTOMER)));

        assertThrows(ConflictException.class, () -> service.updateProfile(id, data));
        verify(repository, never()).updateProfile(any(), any());
    }

    @Test
    void updateProfile_userNotFound() {
        UUID id = UUID.randomUUID();
        Users data = buildUser(null, "new@email.com", null);

        when(repository.findUserByEmail("new@email.com")).thenReturn(Optional.empty());
        when(repository.updateProfile(id, data)).thenReturn(0);

        NotFoundException exception = assertThrows(NotFoundException.class, () -> service.updateProfile(id, data));
        assertEquals("User with id " + id + " not found", exception.getMessage());
    }

    @Test
    void updateProfile_onlyFirstName_doesNotCheckEmail() {
        UUID id = UUID.randomUUID();
        Users data = new Users(null, null, null, null, "David", null, null, null);

        when(repository.updateProfile(id, data)).thenReturn(1);
        when(repository.findUserById(id)).thenReturn(Optional.of(buildUser(id, "email@email.com", Role.CUSTOMER)));

        assertDoesNotThrow(() -> service.updateProfile(id, data));
        verify(repository, never()).findUserByEmail(any());
    }

    @Test
    void updateProfile_noFields_invalidInput() {
        UUID id = UUID.randomUUID();

        InvalidInputException exception = assertThrows(InvalidInputException.class,
            () -> service.updateProfile(id, new Users()));

        assertEquals("At least one field must be provided", exception.getMessage());
        verify(repository, never()).updateProfile(any(), any());
    }

    @Test
    void updateUser_onlyRole_ok() {
        UUID id = UUID.randomUUID();
        Users data = new Users(null, null, null, Role.ADMIN, null, null, null, null);

        when(repository.updateUser(id, data)).thenReturn(1);
        when(repository.findUserById(id)).thenReturn(Optional.of(buildUser(id, "user@email.com", Role.ADMIN)));

        assertEquals(Role.ADMIN, service.updateUser(id, data, UUID.randomUUID()).getRole());
        verify(repository, never()).findUserByEmail(any());
    }

    @Test
    void updateUser_adminUpdatesOwnNameWithoutRole_ok() {
        UUID adminId = UUID.randomUUID();
        Users data = new Users(null, null, null, null, "Nuevo", null, null, null);

        when(repository.updateUser(adminId, data)).thenReturn(1);
        when(repository.findUserById(adminId)).thenReturn(Optional.of(buildUser(adminId, "admin@email.com", Role.ADMIN)));

        assertDoesNotThrow(() -> service.updateUser(adminId, data, adminId));
    }

    @Test
    void updateUser_noFields_invalidInput() {
        assertThrows(InvalidInputException.class,
            () -> service.updateUser(UUID.randomUUID(), new Users(), UUID.randomUUID()));
        verify(repository, never()).updateUser(any(), any());
    }

    @Test
    void updateUser_adminChangesRole_ok() {
        UUID id = UUID.randomUUID();
        UUID adminId = UUID.randomUUID();
        Users data = buildUser(null, "user@email.com", Role.ADMIN);
        Users updated = buildUser(id, "user@email.com", Role.ADMIN);

        when(repository.findUserByEmail("user@email.com")).thenReturn(Optional.empty());
        when(repository.updateUser(id, data)).thenReturn(1);
        when(repository.findUserById(id)).thenReturn(Optional.of(updated));

        Users result = service.updateUser(id, data, adminId);

        assertEquals(Role.ADMIN, result.getRole());
        verify(repository).updateUser(id, data);
    }

    @Test
    void updateUser_adminRemovesOwnAdminRole_rejected() {
        UUID adminId = UUID.randomUUID();
        Users data = buildUser(null, "admin@email.com", Role.CUSTOMER);

        BusinessRuleViolationException exception = assertThrows(BusinessRuleViolationException.class,
            () -> service.updateUser(adminId, data, adminId));

        assertEquals("You cannot remove your own admin role", exception.getMessage());
        verify(repository, never()).updateUser(any(), any());
    }

    @Test
    void updateUser_adminUpdatesOwnDataKeepingRole_ok() {
        UUID adminId = UUID.randomUUID();
        Users data = buildUser(null, "admin@email.com", Role.ADMIN);

        when(repository.findUserByEmail("admin@email.com")).thenReturn(Optional.empty());
        when(repository.updateUser(adminId, data)).thenReturn(1);
        when(repository.findUserById(adminId)).thenReturn(Optional.of(buildUser(adminId, "admin@email.com", Role.ADMIN)));

        assertDoesNotThrow(() -> service.updateUser(adminId, data, adminId));
    }

    @Test
    void updateUser_emailUsedByAnotherUser_conflict() {
        UUID id = UUID.randomUUID();
        Users data = buildUser(null, "taken@email.com", Role.CUSTOMER);

        when(repository.findUserByEmail("taken@email.com"))
            .thenReturn(Optional.of(buildUser(UUID.randomUUID(), "taken@email.com", Role.CUSTOMER)));

        assertThrows(ConflictException.class, () -> service.updateUser(id, data, UUID.randomUUID()));
        verify(repository, never()).updateUser(any(), any());
    }

    @Test
    void updateUser_userNotFound() {
        UUID id = UUID.randomUUID();
        Users data = buildUser(null, "user@email.com", Role.CUSTOMER);

        when(repository.findUserByEmail("user@email.com")).thenReturn(Optional.empty());
        when(repository.updateUser(id, data)).thenReturn(0);

        NotFoundException exception = assertThrows(NotFoundException.class,
            () -> service.updateUser(id, data, UUID.randomUUID()));
        assertEquals("User with id " + id + " not found", exception.getMessage());
    }

    @Test
    void deleteUser_ok() {
        UUID id = UUID.randomUUID();
        when(repository.findUserById(id)).thenReturn(Optional.of(buildUser(id, "a@a.com", Role.CUSTOMER)));

        assertDoesNotThrow(() -> service.deleteUser(id));

        verify(repository).deactivateUser(id);
    }

    @Test
    void deleteUser_notFound() {
        UUID id = UUID.randomUUID();
        when(repository.findUserById(id)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
            NotFoundException.class,
            () -> service.deleteUser(id)
        );

        assertEquals("User with id " + id + " not found", exception.getMessage());
        verify(repository, never()).deactivateUser(any());
    }
}
