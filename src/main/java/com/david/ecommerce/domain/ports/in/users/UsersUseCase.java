package com.david.ecommerce.domain.ports.in.users;

import com.david.ecommerce.domain.model.users.Users;

import java.util.List;
import java.util.UUID;

public interface UsersUseCase {

    List<Users> findAllUsers();

    Users findUserById(UUID id);

    Users updateProfile(UUID userId, Users data);

    Users updateUser(UUID id, Users data, UUID adminId);

    void deleteUser(UUID id);
}
