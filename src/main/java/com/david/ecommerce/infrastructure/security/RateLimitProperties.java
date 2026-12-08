package com.david.ecommerce.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.rate-limit")
public record RateLimitProperties(
    boolean enabled,
    int generalPerMinute,
    int authPerMinute,
    int paymentsPerMinute,
    String clientIpHeader
) {
}
