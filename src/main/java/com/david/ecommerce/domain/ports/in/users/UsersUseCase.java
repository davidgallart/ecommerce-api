package com.david.ecommerce.domain.ports.in.users;

import com.david.ecommerce.domain.model.users.Users;
import com.david.ecommerce.infrastructure.controller.users.request.UserRequest;

import java.util.List;
import java.util.UUID;

public interface UsersUseCase {
    List<Users> findAllUsers();

    Users findUserById(UUID id);
    void updateUser(UUID id, UserRequest user);
    void deleteUser(UUID id);
}
