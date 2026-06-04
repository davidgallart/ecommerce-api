package com.david.ecommerce.domain.ports.out.users;

import com.david.ecommerce.domain.model.users.Users;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UsersRepository {
    List<Users> findAllUsers();
    Optional<Users> findUserById(UUID id);
    int updateUser(UUID id, Users user);
    void deleteUser(UUID id);
}
