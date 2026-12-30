package com.david.ecommerce.domain.ports.in.security;

import com.david.ecommerce.domain.model.security.AuthTokens;
import com.david.ecommerce.domain.model.users.Users;

public interface SessionUseCase {
    AuthTokens open(Users user);

    AuthTokens renew(String refreshToken);

    void deleteExpired();
}
