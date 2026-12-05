package com.david.ecommerce.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

@ConfigurationProperties(prefix = "app.metrics")
public record MetricsProperties(String username, String password) {

    public boolean isConfigured() {
        return StringUtils.hasText(username) && StringUtils.hasText(password);
    }
}
