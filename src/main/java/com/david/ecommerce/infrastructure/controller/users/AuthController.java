package com.david.ecommerce.infrastructure.controller.users;

import com.david.ecommerce.domain.ports.in.security.AuthUseCase;
import com.david.ecommerce.infrastructure.controller.users.request.LoginRequest;
import com.david.ecommerce.infrastructure.controller.users.response.AuthResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Auth")
@SecurityRequirements
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthUseCase authService;

    @Operation(summary = "Log in",
        description = "Returns a JWT. Click Authorize and paste it to call the protected endpoints. "
            + "Limited to 3 attempts per minute per IP.")
    @ApiResponse(responseCode = "200", description = "JWT for the user")
    @ApiResponse(responseCode = "400", description = "Invalid email or missing password")
    @ApiResponse(responseCode = "401", description = "Invalid credentials")
    @ApiResponse(responseCode = "429", description = "Too many login attempts")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return new AuthResponse(authService.login(req.getEmail(), req.getPassword()));
    }
}
