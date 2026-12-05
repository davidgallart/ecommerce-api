package com.david.ecommerce.infrastructure.security;

import com.david.ecommerce.domain.ports.out.users.UsersRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ActuatorSecurityTest.TestActuatorController.class)
@Import({SecurityConfig.class, MetricsSecurityConfig.class, SecurityErrorHandler.class,
    ActuatorSecurityTest.TestActuatorController.class})
@TestPropertySource(properties = {
    "app.metrics.username=metrics",
    "app.metrics.password=secret",
    "app.rate-limit.enabled=true",
    "app.rate-limit.general-per-minute=1",
    "app.rate-limit.auth-per-minute=1",
    "app.rate-limit.payments-per-minute=1"
})
class ActuatorSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UsersRepository usersRepository;

    @Test
    void health_isPublicAndNeverRateLimited() throws Exception {
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
        }
    }

    @Test
    void prometheus_withoutCredentials_returns401() throws Exception {
        mockMvc.perform(get("/actuator/prometheus")).andExpect(status().isUnauthorized());
    }

    @Test
    void prometheus_wrongCredentials_returns401() throws Exception {
        mockMvc.perform(get("/actuator/prometheus").with(httpBasic("metrics", "wrong")))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void prometheus_validCredentials_returns200() throws Exception {
        mockMvc.perform(get("/actuator/prometheus").with(httpBasic("metrics", "secret")))
            .andExpect(status().isOk());
    }

    @Test
    void otherEndpoints_stillRequireToken() throws Exception {
        mockMvc.perform(get("/product/all")).andExpect(status().isUnauthorized());
    }

    @Nested
    @TestPropertySource(properties = "app.metrics.password=")
    class WithoutMetricsPassword {

        @Test
        void prometheus_isAlwaysRejected() throws Exception {
            mockMvc.perform(get("/actuator/prometheus").with(httpBasic("metrics", "")))
                .andExpect(status().isUnauthorized());
        }
    }

    @RestController
    static class TestActuatorController {

        @GetMapping("/actuator/health")
        String health() {
            return "UP";
        }

        @GetMapping("/actuator/prometheus")
        String prometheus() {
            return "metrics";
        }
    }
}
