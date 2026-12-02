package com.david.ecommerce.infrastructure.controller.users;

import com.david.ecommerce.domain.ports.in.security.AuthUseCase;
import com.david.ecommerce.infrastructure.controller.users.request.RegisterRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.registration", name = "enabled", havingValue = "true", matchIfMissing = true)
public class RegistrationController {

    private final AuthUseCase authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody RegisterRequest req) {
        authService.register(req.getEmail(), req.getPassword(), req.getFirstName(), req.getLastName());
    }
}
