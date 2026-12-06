package com.david.ecommerce.domain.ports.out.users;

import com.david.ecommerce.domain.model.users.Role;
import com.david.ecommerce.domain.model.users.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface UsersRepository {

    Page<Users> findAllUsers(Pageable pageable);

    void createUser(Users user);

    Optional<Users> findUserById(UUID id);
    Optional<Users> findActiveUserById(UUID id);

    Optional<Users> findUserByEmail(String email);

    boolean existsByRole(Role role);

    int updateProfile(UUID id, Users user);

    int updateUser(UUID id, Users user);

    void deactivateUser(UUID id);
}
