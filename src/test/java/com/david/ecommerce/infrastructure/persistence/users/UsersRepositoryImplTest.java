package com.david.ecommerce.infrastructure.persistence.users;

import com.david.ecommerce.domain.model.users.Role;
import com.david.ecommerce.domain.model.users.Users;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.users.UsersEntity;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.users.UsersJpaRepository;
import com.david.ecommerce.infrastructure.persistence.mappers.users.UsersMapper;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsersRepositoryImplTest {

    @Mock
    private UsersJpaRepository jpaRepository;

    @Mock
    private UsersMapper mapper;

    @InjectMocks
    private UsersRepositoryImpl repository;

    @Test
    void findAllUsers_ok() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("createdAt"));
        UsersEntity entity = new UsersEntity();
        Users user = new Users();

        when(jpaRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity), pageable, 1));
        when(mapper.toDomain(entity)).thenReturn(user);

        Page<Users> result = repository.findAllUsers(pageable);

        assertEquals(List.of(user), result.getContent());
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void findUserById_ok() {
        UUID id = UUID.randomUUID();

        UsersEntity entity = new UsersEntity();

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

        when(jpaRepository.findById(id))
            .thenReturn(Optional.of(entity));

        when(mapper.toDomain(entity))
            .thenReturn(user);

        Optional<Users> result = repository.findUserById(id);

        assertTrue(result.isPresent());
        assertEquals(user, result.get());

        verify(jpaRepository).findById(id);
        verify(mapper).toDomain(entity);
    }

    @Test
    void findUserById_empty() {
        UUID id = UUID.randomUUID();

        when(jpaRepository.findById(id))
            .thenReturn(Optional.empty());

        Optional<Users> result = repository.findUserById(id);

        assertTrue(result.isEmpty());

        verify(jpaRepository).findById(id);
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
            Instant.now(),
            true
        );

        when(jpaRepository.update(
            id,
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            "CUSTOMER"
        )).thenReturn(1);

        int result = repository.updateUser(id, user);

        assertEquals(1, result);

        verify(jpaRepository).update(
            id,
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            "CUSTOMER"
        );
    }

    @Test
    void updateProfile_ok_doesNotTouchRole() {
        UUID id = UUID.randomUUID();
        Users user = new Users(id, "email@email.com", "password", Role.ADMIN, "Nombre", "Apellido", Instant.now(), true);

        when(jpaRepository.updateProfile(id, "email@email.com", "Nombre", "Apellido")).thenReturn(1);

        assertEquals(1, repository.updateProfile(id, user));

        verify(jpaRepository).updateProfile(id, "email@email.com", "Nombre", "Apellido");
        verifyNoMoreInteractions(jpaRepository);
    }

    @Test
    void updateUser_withoutRole_passesNullRole() {
        UUID id = UUID.randomUUID();
        Users user = new Users(id, null, null, null, "Nombre", null, null, null);

        when(jpaRepository.update(id, null, "Nombre", null, null)).thenReturn(1);

        assertEquals(1, repository.updateUser(id, user));
        verify(jpaRepository).update(id, null, "Nombre", null, null);
    }

    @Test
    void createUser_ok() {
        Users user = new Users();
        UsersEntity entity = new UsersEntity();

        when(mapper.toEntity(user)).thenReturn(entity);

        repository.createUser(user);

        verify(jpaRepository).save(entity);
    }

    @Test
    void findUserByEmail_ok() {
        UsersEntity entity = new UsersEntity();
        Users user = new Users();

        when(jpaRepository.findByEmail("email@email.com")).thenReturn(Optional.of(entity));
        when(mapper.toDomain(entity)).thenReturn(user);

        assertEquals(Optional.of(user), repository.findUserByEmail("email@email.com"));
    }

    @Test
    void existsByRole_ok() {
        when(jpaRepository.existsByRole(Role.ADMIN)).thenReturn(true);

        assertTrue(repository.existsByRole(Role.ADMIN));
    }

    @Test
    void deactivateUser_ok() {
        UUID id = UUID.randomUUID();

        repository.deactivateUser(id);

        verify(jpaRepository).deactivate(id);
    }
}
