package com.david.ecommerce.application.service.security;

import com.david.ecommerce.domain.exceptions.ConflictException;
import com.david.ecommerce.domain.exceptions.InvalidCredentialsException;
import com.david.ecommerce.domain.model.users.Role;
import com.david.ecommerce.domain.ports.in.cart.CartUseCase;
import com.david.ecommerce.infrastructure.controller.users.request.LoginRequest;
import com.david.ecommerce.infrastructure.controller.users.request.RegisterRequest;
import com.david.ecommerce.infrastructure.controller.users.response.AuthResponse;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.users.UsersEntity;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.users.UsersJpaRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AuthService {

    private final UsersJpaRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CartUseCase cartService;


    public void register(RegisterRequest req) {

        if (userRepository.findByEmail(req.email).isPresent()) {
            throw new ConflictException("Email already in use");
        }

        UsersEntity user = new UsersEntity();
        user.setId(UUID.randomUUID());
        user.setEmail(req.email);
        user.setPasswordHash(passwordEncoder.encode(req.password));
        user.setRole(Role.CUSTOMER);
        user.setFirstName(req.firstName);
        user.setLastName(req.lastName);
        user.setCreatedAt(Instant.now());

        userRepository.save(user);
        log.info("User {} has been created", user.getId());
        cartService.createCart(user.getId());
        log.info("Cart for user {} has been created", user.getId());
    }

    public AuthResponse login(LoginRequest req) {

        UsersEntity user = userRepository.findByEmail(req.email)
            .orElseThrow(() -> new InvalidCredentialsException());

        if (!passwordEncoder.matches(req.password, user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        String token = jwtService.generateToken(user);

        return new AuthResponse(token);
    }
}
