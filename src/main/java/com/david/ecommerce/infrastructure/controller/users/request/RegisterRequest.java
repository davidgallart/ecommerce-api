package com.david.ecommerce.infrastructure.controller.users.request;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RegisterRequest {
    public String email;
    public String password;
    public String firstName;
    public String lastName;
}