package com.david.ecommerce.infrastructure.controller.users.response;

import com.david.ecommerce.domain.model.users.Role;

import java.time.Instant;
import java.util.UUID;

public record UsersResponse(
    UUID id,
    String email,
    Role role,
    String firstName,
    String lastName,
    Instant createdAt,
    Boolean active
) {
}