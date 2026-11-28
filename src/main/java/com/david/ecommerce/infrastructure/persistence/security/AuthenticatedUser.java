package com.david.ecommerce.infrastructure.persistence.security;

import com.david.ecommerce.domain.model.users.Role;

import java.util.UUID;

public record AuthenticatedUser(
    UUID id,
    String email,
    Role role
) {
}
