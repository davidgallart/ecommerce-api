package com.david.ecommerce.domain.ports.in.security;

import com.david.ecommerce.domain.model.security.AuthTokens;
import com.david.ecommerce.domain.model.users.Role;

public interface AuthUseCase {
    void register(String email, String rawPassword, String firstName, String lastName);
    AuthTokens login(String email, String rawPassword);
    boolean adminExists();
    void createUserIfMissing(String email, String rawPassword, Role role, String firstName, String lastName);
}
