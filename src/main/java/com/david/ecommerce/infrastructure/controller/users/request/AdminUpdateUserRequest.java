package com.david.ecommerce.infrastructure.controller.users.request;

import com.david.ecommerce.domain.model.users.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AdminUpdateUserRequest(
    @Email @Size(max = 255) @Pattern(regexp = ".*\\S.*", message = "must not be blank") String email,
    @Size(max = 100) @Pattern(regexp = ".*\\S.*", message = "must not be blank") String firstName,
    @Size(max = 100) @Pattern(regexp = ".*\\S.*", message = "must not be blank") String lastName,
    Role role
) {
}
