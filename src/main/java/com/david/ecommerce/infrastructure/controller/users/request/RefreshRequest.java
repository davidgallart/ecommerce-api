package com.david.ecommerce.infrastructure.controller.users.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefreshRequest(
    @NotBlank @Size(max = 100) String refreshToken
) {
}
