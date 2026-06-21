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

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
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
        List<UsersEntity> entities = List.of(new UsersEntity());
        List<Users> users = List.of(new Users());

        when(jpaRepository.findAll()).thenReturn(entities);
        when(mapper.toDomain(entities)).thenReturn(users);

        List<Users> result = repository.findAllUsers();

        assertEquals(users, result);

        verify(jpaRepository).findAll();
        verify(mapper).toDomain(entities);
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
            Instant.now()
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
            Instant.now()
        );

        when(jpaRepository.update(
            id,
            user.getEmail(),
            user.getFirstName(),
            user.getLastName()
        )).thenReturn(1);

        int result = repository.updateUser(id, user);

        assertEquals(1, result);

        verify(jpaRepository).update(
            id,
            user.getEmail(),
            user.getFirstName(),
            user.getLastName()
        );
    }

    @Test
    void deleteUser_ok() {
        UUID id = UUID.randomUUID();

        repository.deleteUser(id);

        verify(jpaRepository).deleteById(id);
    }
}
