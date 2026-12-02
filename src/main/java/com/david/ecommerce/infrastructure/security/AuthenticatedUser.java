package com.david.ecommerce.infrastructure.security;

import com.david.ecommerce.domain.model.users.Role;

import java.util.UUID;

public record AuthenticatedUser(
    UUID id,
    String email,
    Role role
) {
}
