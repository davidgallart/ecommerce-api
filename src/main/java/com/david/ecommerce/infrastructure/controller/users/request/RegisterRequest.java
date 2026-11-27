package com.david.ecommerce.infrastructure.controller.users.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RegisterRequest {
    @NotBlank
    @Email
    @Size(max = 255)
    public String email;
    @NotBlank
    @Size(min = 8, max = 100)
    public String password;
    @NotBlank
    @Size(max = 100)
    public String firstName;
    @NotBlank
    @Size(max = 100)
    public String lastName;
}
