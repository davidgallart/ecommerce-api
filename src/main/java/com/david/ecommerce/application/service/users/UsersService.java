package com.david.ecommerce.application.service.users;

import com.david.ecommerce.domain.model.users.Users;
import com.david.ecommerce.domain.ports.in.users.UsersUseCase;
import com.david.ecommerce.domain.ports.out.users.UsersRepository;
import com.david.ecommerce.infrastructure.controller.users.request.UserRequest;
import com.david.ecommerce.infrastructure.persistence.mappers.users.UsersMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UsersService implements UsersUseCase {
    private final UsersRepository repository;
    private final UsersMapper mapper;


    @Override
    public List<Users> findAllUsers() {
        return repository.findAllUsers();
    }

    @Override
    public Users findUserById(UUID id) {
        try {
            return repository.findUserById(id).get();
        } catch (RuntimeException e) {
            throw new RuntimeException("User with id " + id + " not found");
        }
    }

    @Override
    public void updateUser(UUID id, UserRequest user) {
        int updated =
            repository.updateUser(id, mapper.fromRequest(user));
        if (updated == 0) {
            throw new RuntimeException("User with id " + id + " not found");
        }
    }

    @Override
    public void deleteUser(UUID id) {
        try {
            repository.deleteUser(id);
        } catch (RuntimeException e) {
            throw new RuntimeException("User with id " + id + " not found");
        }


    }
}
