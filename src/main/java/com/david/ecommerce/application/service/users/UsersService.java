package com.david.ecommerce.application.service.users;

import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.users.Users;
import com.david.ecommerce.domain.ports.in.users.UsersUseCase;
import com.david.ecommerce.domain.ports.out.users.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UsersService implements UsersUseCase {
    private final UsersRepository repository;

    @Override
    public List<Users> findAllUsers() {
        return repository.findAllUsers();
    }

    @Override
    public Users findUserById(UUID id) {
        return repository.findUserById(id)
            .orElseThrow(() -> new NotFoundException("User with id " + id + " not found"));
    }

    @Override
    public void updateUser(UUID id, Users user) {
        int updated =
            repository.updateUser(id, user);
        if (updated == 0) {
            throw new NotFoundException("User with id " + id + " not found");
        }
    }

    @Override
    public void deleteUser(UUID id) {
        try {
            repository.deleteUser(id);
        } catch (RuntimeException e) {
            throw new NotFoundException("User with id " + id + " not found");
        }


    }
}
