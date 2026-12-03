package com.david.ecommerce.application.service.users;

import com.david.ecommerce.application.service.PageableSanitizer;
import com.david.ecommerce.domain.exceptions.BusinessRuleViolationException;
import com.david.ecommerce.domain.exceptions.ConflictException;
import com.david.ecommerce.domain.exceptions.InvalidInputException;
import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.users.Role;
import com.david.ecommerce.domain.model.users.Users;
import com.david.ecommerce.domain.ports.in.users.UsersUseCase;
import com.david.ecommerce.domain.ports.out.users.UsersRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UsersService implements UsersUseCase {
    private static final Set<String> SORT_FIELDS = Set.of("email", "firstName", "lastName", "createdAt");

    private final UsersRepository repository;

    @Override
    public Page<Users> findAllUsers(Pageable pageable) {
        return repository.findAllUsers(
            PageableSanitizer.sanitize(pageable, SORT_FIELDS, "createdAt", Sort.Direction.DESC));
    }

    @Override
    public Users findUserById(UUID id) {
        return repository.findUserById(id)
            .orElseThrow(() -> new NotFoundException("User with id " + id + " not found"));
    }

    @Override
    @Transactional
    public Users updateProfile(UUID userId, Users data) {
        if (data.getEmail() == null && data.getFirstName() == null && data.getLastName() == null) {
            throw new InvalidInputException("At least one field must be provided");
        }
        ensureEmailAvailable(data.getEmail(), userId);
        if (repository.updateProfile(userId, data) == 0) {
            throw new NotFoundException("User with id " + userId + " not found");
        }
        return findUserById(userId);
    }

    @Override
    @Transactional
    public Users updateUser(UUID id, Users data, UUID adminId) {
        if (data.getEmail() == null && data.getFirstName() == null
            && data.getLastName() == null && data.getRole() == null) {
            throw new InvalidInputException("At least one field must be provided");
        }
        if (id.equals(adminId) && data.getRole() != null && data.getRole() != Role.ADMIN) {
            throw new BusinessRuleViolationException("You cannot remove your own admin role");
        }
        ensureEmailAvailable(data.getEmail(), id);
        if (repository.updateUser(id, data) == 0) {
            throw new NotFoundException("User with id " + id + " not found");
        }
        return findUserById(id);
    }

    @Override
    @Transactional
    public void deleteUser(UUID id) {
        findUserById(id);
        repository.deactivateUser(id);
    }

    private void ensureEmailAvailable(String email, UUID userId) {
        if (email == null) {
            return;
        }
        repository.findUserByEmail(email)
            .filter(existing -> !existing.getId().equals(userId))
            .ifPresent(existing -> {
                throw new ConflictException("Email already in use");
            });
    }
}
