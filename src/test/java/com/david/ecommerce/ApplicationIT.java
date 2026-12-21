package com.david.ecommerce;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest(properties = {
    "app.security.jwt.secret=integration-test-secret-key-with-at-least-32-chars",
    "app.security.jwt.exp-minutes=60",
    "app.seed.admin-email="
})
@Import(TestcontainersConfiguration.class)
class ApplicationIT {

    @Test
    void contextLoads_ok() {
    }
}
