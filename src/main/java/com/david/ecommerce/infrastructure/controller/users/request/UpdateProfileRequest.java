package com.david.ecommerce.infrastructure.controller.users.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @Email @Size(max = 255) @Pattern(regexp = ".*\\S.*", message = "must not be blank") String email,
    @Size(max = 100) @Pattern(regexp = ".*\\S.*", message = "must not be blank") String firstName,
    @Size(max = 100) @Pattern(regexp = ".*\\S.*", message = "must not be blank") String lastName
) {
}
