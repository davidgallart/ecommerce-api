package com.david.ecommerce.domain.ports.out.users;

import com.david.ecommerce.domain.model.users.Users;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UsersRepository {

    List<Users> findAllUsers();

    void createUser(Users user);

    Optional<Users> findUserById(UUID id);
    Optional<Users> findActiveUserById(UUID id);

    Optional<Users> findUserByEmail(String email);

    int updateProfile(UUID id, Users user);

    int updateUser(UUID id, Users user);

    void deactivateUser(UUID id);
}
