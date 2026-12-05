package com.david.ecommerce.infrastructure.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableConfigurationProperties(MetricsProperties.class)
public class MetricsSecurityConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain metricsFilterChain(HttpSecurity http, MetricsProperties properties,
                                                  SecurityErrorHandler securityErrorHandler) throws Exception {
        http
            .securityMatcher("/actuator/prometheus")
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationManager(new ProviderManager(new MetricsAuthenticationProvider(properties)))
            .authorizeHttpRequests(auth -> {
                if (properties.isConfigured()) {
                    auth.anyRequest().hasAuthority("METRICS");
                } else {
                    auth.anyRequest().denyAll();
                }
            })
            .httpBasic(basic -> basic.authenticationEntryPoint(securityErrorHandler))
            .exceptionHandling(e -> e
                .authenticationEntryPoint(securityErrorHandler)
                .accessDeniedHandler(securityErrorHandler)
            );

        return http.build();
    }
}
