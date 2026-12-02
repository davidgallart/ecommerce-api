package com.david.ecommerce.domain.ports.in.security;

public interface AuthUseCase {
    void register(String email, String rawPassword, String firstName, String lastName);
    String login(String email, String rawPassword);
}
