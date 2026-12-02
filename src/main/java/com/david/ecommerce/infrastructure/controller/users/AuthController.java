package com.david.ecommerce.infrastructure.controller.users;

import com.david.ecommerce.domain.ports.in.security.AuthUseCase;
import com.david.ecommerce.infrastructure.controller.users.request.LoginRequest;
import com.david.ecommerce.infrastructure.controller.users.response.AuthResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthUseCase authService;

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return new AuthResponse(authService.login(req.getEmail(), req.getPassword()));
    }
}
