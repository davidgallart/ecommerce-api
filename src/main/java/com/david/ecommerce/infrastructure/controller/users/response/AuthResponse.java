package com.david.ecommerce.infrastructure.controller.users.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class AuthResponse {
    public String accessToken;
    public String refreshToken;
}
