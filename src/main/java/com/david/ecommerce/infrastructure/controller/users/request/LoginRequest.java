package com.david.ecommerce.infrastructure.controller.users.request;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LoginRequest {
    public String email;
    public String password;
}
