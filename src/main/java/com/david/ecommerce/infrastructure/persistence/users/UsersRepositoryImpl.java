package com.david.ecommerce.infrastructure.persistence.users;

import com.david.ecommerce.domain.model.users.Role;
import com.david.ecommerce.domain.model.users.Users;
import com.david.ecommerce.domain.ports.out.users.UsersRepository;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.users.UsersJpaRepository;
import com.david.ecommerce.infrastructure.persistence.mappers.users.UsersMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UsersRepositoryImpl implements UsersRepository {

    private final UsersJpaRepository repository;
    private final UsersMapper mapper;

    @Override
    public Page<Users> findAllUsers(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public void createUser(Users user) {
        repository.save(mapper.toEntity(user));
    }

    @Override
    public Optional<Users> findUserById(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Users> findActiveUserById(UUID id) {
        return repository.findByIdAndActiveTrue(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Users> findUserByEmail(String email) {
        return repository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public boolean existsByRole(Role role) {
        return repository.existsByRole(role);
    }

    @Override
    public int updateProfile(UUID id, Users user) {
        return repository.updateProfile(id, user.getEmail(), user.getFirstName(), user.getLastName());
    }

    @Override
    public int updateUser(UUID id, Users user) {
        return repository.update(id, user.getEmail(), user.getFirstName(), user.getLastName(),
            user.getRole() == null ? null : user.getRole().name());
    }

    @Override
    public void deactivateUser(UUID id) {
        repository.deactivate(id);
    }
}
