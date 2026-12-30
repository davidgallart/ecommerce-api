package com.david.ecommerce.infrastructure.controller.users;

import com.david.ecommerce.domain.model.security.AuthTokens;
import com.david.ecommerce.domain.ports.in.security.AuthUseCase;
import com.david.ecommerce.domain.ports.in.security.SessionUseCase;
import com.david.ecommerce.infrastructure.controller.users.request.LoginRequest;
import com.david.ecommerce.infrastructure.controller.users.request.RefreshRequest;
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
    private final SessionUseCase sessionService;

    @Operation(summary = "Log in",
        description = "Returns an access token (JWT) and a refresh token. Click Authorize and paste the access token "
            + "to call the protected endpoints. "
            + "Limited to 3 attempts per minute per IP.")
    @ApiResponse(responseCode = "200", description = "Access token and refresh token of the user")
    @ApiResponse(responseCode = "400", description = "Invalid email or missing password")
    @ApiResponse(responseCode = "401", description = "Invalid credentials")
    @ApiResponse(responseCode = "429", description = "Too many login attempts")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return toResponse(authService.login(req.getEmail(), req.getPassword()));
    }

    @Operation(summary = "Renew the tokens",
        description = "Exchanges a refresh token for a new access token and a new refresh token. "
            + "Each refresh token works only once: sending a used one closes all the sessions of the user.")
    @ApiResponse(responseCode = "200", description = "New access token and refresh token")
    @ApiResponse(responseCode = "400", description = "Missing refresh token")
    @ApiResponse(responseCode = "401", description = "Refresh token unknown, expired or already used")
    @ApiResponse(responseCode = "429", description = "Too many requests")
    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return toResponse(sessionService.renew(request.refreshToken()));
    }

    private AuthResponse toResponse(AuthTokens tokens) {
        return new AuthResponse(tokens.accessToken(), tokens.refreshToken());
    }
}
