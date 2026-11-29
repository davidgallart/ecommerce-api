package com.david.ecommerce.application.service.security;

import com.david.ecommerce.domain.exceptions.ConflictException;
import com.david.ecommerce.domain.exceptions.InvalidCredentialsException;
import com.david.ecommerce.domain.model.users.Role;
import com.david.ecommerce.domain.model.users.Users;
import com.david.ecommerce.domain.ports.in.cart.CartUseCase;
import com.david.ecommerce.domain.ports.out.users.UsersRepository;
import com.david.ecommerce.infrastructure.controller.users.request.LoginRequest;
import com.david.ecommerce.infrastructure.controller.users.request.RegisterRequest;
import com.david.ecommerce.infrastructure.controller.users.response.AuthResponse;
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

    private final UsersRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CartUseCase cartService;


    public void register(RegisterRequest req) {

        if (userRepository.findUserByEmail(req.email).isPresent()) {
            throw new ConflictException("Email already in use");
        }

        Users user = new Users(
            UUID.randomUUID(),
            req.email,
            passwordEncoder.encode(req.password),
            Role.CUSTOMER,
            req.firstName,
            req.lastName,
            Instant.now(),
            true
        );

        userRepository.createUser(user);
        log.info("User {} has been created", user.getId());
        cartService.createCart(user.getId());
        log.info("Cart for user {} has been created", user.getId());
    }

    public AuthResponse login(LoginRequest req) {

        Users user = userRepository.findUserByEmail(req.email)
            .orElseThrow(InvalidCredentialsException::new);

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new InvalidCredentialsException();
        }

        if (!passwordEncoder.matches(req.password, user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        String token = jwtService.generateToken(user);

        return new AuthResponse(token);
    }
}
