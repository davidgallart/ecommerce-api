package com.david.ecommerce.infrastructure.controller.users;

import com.david.ecommerce.domain.ports.in.security.AuthUseCase;
import com.david.ecommerce.infrastructure.controller.users.request.RegisterRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Auth")
@SecurityRequirements
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.registration", name = "enabled", havingValue = "true", matchIfMissing = true)
public class RegistrationController {

    private final AuthUseCase authService;

    @Operation(summary = "Register a customer", description = "Creates a CUSTOMER user with an empty cart.")
    @ApiResponse(responseCode = "201", description = "User created")
    @ApiResponse(responseCode = "400", description = "Invalid values")
    @ApiResponse(responseCode = "409", description = "Email already in use")
    @ApiResponse(responseCode = "429", description = "Too many requests")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody RegisterRequest req) {
        authService.register(req.getEmail(), req.getPassword(), req.getFirstName(), req.getLastName());
    }
}
