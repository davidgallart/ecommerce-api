package com.david.ecommerce.domain.ports.out.security;

import com.david.ecommerce.domain.model.users.Users;

public interface TokenGenerator {
    String generateToken(Users user);
}
