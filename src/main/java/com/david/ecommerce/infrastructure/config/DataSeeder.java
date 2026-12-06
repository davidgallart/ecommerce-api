package com.david.ecommerce.infrastructure.config;

import com.david.ecommerce.domain.model.users.Role;
import com.david.ecommerce.domain.ports.in.security.AuthUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
@EnableConfigurationProperties(SeedProperties.class)
public class DataSeeder implements ApplicationRunner {

    static final int DEMO_USERS = 5;

    private final AuthUseCase authService;
    private final SeedProperties properties;

    @Override
    public void run(ApplicationArguments args) {
        boolean seedAdmin = StringUtils.hasText(properties.adminEmail()) && StringUtils.hasText(properties.adminPassword());
        boolean seedDemoUsers = properties.demoUsers() && StringUtils.hasText(properties.demoUserPassword());

        if (!seedAdmin && !seedDemoUsers || authService.adminExists()) {
            return;
        }

        if (seedAdmin) {
            authService.createUserIfMissing(properties.adminEmail(), properties.adminPassword(), Role.ADMIN, "Admin", "Admin");
        }

        if (seedDemoUsers) {
            for (int i = 1; i <= DEMO_USERS; i++) {
                authService.createUserIfMissing("user" + i + "@demo.local", properties.demoUserPassword(),
                    Role.CUSTOMER, "Demo", "User" + i);
            }
        }
    }
}
