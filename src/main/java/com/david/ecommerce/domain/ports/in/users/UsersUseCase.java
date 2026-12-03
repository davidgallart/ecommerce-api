package com.david.ecommerce.domain.ports.in.users;

import com.david.ecommerce.domain.model.users.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface UsersUseCase {

    Page<Users> findAllUsers(Pageable pageable);

    Users findUserById(UUID id);

    Users updateProfile(UUID userId, Users data);

    Users updateUser(UUID id, Users data, UUID adminId);

    void deleteUser(UUID id);
}
