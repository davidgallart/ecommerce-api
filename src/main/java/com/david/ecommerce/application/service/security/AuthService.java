package com.david.ecommerce.application.service.security;

import com.david.ecommerce.domain.exceptions.ConflictException;
import com.david.ecommerce.domain.exceptions.InvalidCredentialsException;
import com.david.ecommerce.domain.model.users.Role;
import com.david.ecommerce.domain.model.users.Users;
import com.david.ecommerce.domain.ports.in.cart.CartUseCase;
import com.david.ecommerce.domain.ports.in.security.AuthUseCase;
import com.david.ecommerce.domain.ports.out.security.TokenGenerator;
import com.david.ecommerce.domain.ports.out.users.UsersRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService implements AuthUseCase {

    private final UsersRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenGenerator tokenGenerator;
    private final CartUseCase cartService;

    @Override
    @Transactional
    public void register(String email, String rawPassword, String firstName, String lastName) {

        if (userRepository.findUserByEmail(email).isPresent()) {
            throw new ConflictException("Email already in use");
        }

        createUser(email, rawPassword, Role.CUSTOMER, firstName, lastName);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean adminExists() {
        return userRepository.existsByRole(Role.ADMIN);
    }

    @Override
    @Transactional
    public void createUserIfMissing(String email, String rawPassword, Role role, String firstName, String lastName) {
        if (userRepository.findUserByEmail(email).isPresent()) {
            return;
        }

        createUser(email, rawPassword, role, firstName, lastName);
    }

    private void createUser(String email, String rawPassword, Role role, String firstName, String lastName) {
        Users user = new Users(
            UUID.randomUUID(),
            email,
            passwordEncoder.encode(rawPassword),
            role,
            firstName,
            lastName,
            Instant.now(),
            true
        );

        userRepository.createUser(user);
        log.info("User {} has been created", user.getId());
        cartService.createCart(user.getId());
        log.info("Cart for user {} has been created", user.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public String login(String email, String rawPassword) {

        Users user = userRepository.findUserByEmail(email)
            .orElseThrow(InvalidCredentialsException::new);

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new InvalidCredentialsException();
        }

        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return tokenGenerator.generateToken(user);
    }
}
