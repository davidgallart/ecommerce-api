package com.david.ecommerce.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.seed")
public record SeedProperties(
    String adminEmail,
    String adminPassword,
    boolean demoUsers,
    String demoUserPassword
) {
}
