package com.david.ecommerce.infrastructure.controller.users;

import com.david.ecommerce.application.service.security.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class RegistrationControllerTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
        .withBean(AuthService.class, () -> mock(AuthService.class))
        .withUserConfiguration(RegistrationController.class);

    @Test
    void registrationEnabledByDefault() {
        runner.run(context -> assertThat(context).hasSingleBean(RegistrationController.class));
    }

    @Test
    void registrationEnabledExplicitly() {
        runner.withPropertyValues("app.registration.enabled=true")
            .run(context -> assertThat(context).hasSingleBean(RegistrationController.class));
    }

    @Test
    void registrationDisabled_endpointDoesNotExist() {
        runner.withPropertyValues("app.registration.enabled=false")
            .run(context -> assertThat(context).doesNotHaveBean(RegistrationController.class));
    }
}
