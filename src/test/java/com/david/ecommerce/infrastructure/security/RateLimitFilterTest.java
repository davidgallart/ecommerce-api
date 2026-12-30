package com.david.ecommerce.infrastructure.security;

import com.david.ecommerce.domain.model.users.Role;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RateLimitFilterTest {

    private final SecurityErrorHandler errorWriter =
        new SecurityErrorHandler(JsonMapper.builder().build());

    private RateLimitFilter filter(boolean enabled) {
        return filter(enabled, null);
    }

    private RateLimitFilter filter(boolean enabled, String clientIpHeader) {
        return new RateLimitFilter(new RateLimitProperties(enabled, 2, 1, 1, clientIpHeader), errorWriter);
    }

    private MockHttpServletResponse call(RateLimitFilter filter, String method, String path, String ip) throws Exception {
        return call(filter, method, path, ip, null);
    }

    private MockHttpServletResponse call(RateLimitFilter filter, String method, String path, String ip,
                                         String trueClientIp) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest(method, path);
        request.setRemoteAddr(ip);
        if (trueClientIp != null) {
            request.addHeader("True-Client-IP", trueClientIp);
        }
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        return response;
    }

    private void authenticate(UUID userId) {
        AuthenticatedUser user = new AuthenticatedUser(userId, "a@a.com", Role.CUSTOMER);
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(user, null, List.of()));
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void overLimit_returns429WithRetryAfter() throws Exception {
        RateLimitFilter filter = filter(true);

        assertEquals(200, call(filter, "GET", "/product/all", "1.1.1.1").getStatus());
        assertEquals(200, call(filter, "GET", "/product/all", "1.1.1.1").getStatus());
        MockHttpServletResponse blocked = call(filter, "GET", "/product/all", "1.1.1.1");

        assertEquals(429, blocked.getStatus());
        assertNotNull(blocked.getHeader("Retry-After"));
        assertTrue(Integer.parseInt(blocked.getHeader("Retry-After")) >= 1);
        assertTrue(blocked.getContentAsString().contains("Too many requests"));
    }

    @Test
    void differentIps_haveSeparateLimits() throws Exception {
        RateLimitFilter filter = filter(true);

        call(filter, "GET", "/product/all", "1.1.1.1");
        call(filter, "GET", "/product/all", "1.1.1.1");

        assertEquals(429, call(filter, "GET", "/product/all", "1.1.1.1").getStatus());
        assertEquals(200, call(filter, "GET", "/product/all", "2.2.2.2").getStatus());
    }

    @Test
    void clientIpHeader_isUsedInsteadOfProxyAddress() throws Exception {
        RateLimitFilter filter = filter(true, "True-Client-IP");

        assertEquals(200, call(filter, "POST", "/auth/login", "10.0.0.1", "8.8.8.8").getStatus());
        assertEquals(429, call(filter, "POST", "/auth/login", "10.0.0.2", "8.8.8.8").getStatus());
        assertEquals(200, call(filter, "POST", "/auth/login", "10.0.0.1", "9.9.9.9").getStatus());
    }

    @Test
    void clientIpHeaderMissing_fallsBackToRemoteAddress() throws Exception {
        RateLimitFilter filter = filter(true, "True-Client-IP");

        assertEquals(200, call(filter, "POST", "/auth/login", "1.1.1.1").getStatus());
        assertEquals(429, call(filter, "POST", "/auth/login", "1.1.1.1").getStatus());
        assertEquals(200, call(filter, "POST", "/auth/login", "2.2.2.2").getStatus());
    }

    @Test
    void clientIpHeaderNotConfigured_ignoresTheHeader() throws Exception {
        RateLimitFilter filter = filter(true);

        assertEquals(200, call(filter, "POST", "/auth/login", "1.1.1.1", "8.8.8.8").getStatus());
        assertEquals(200, call(filter, "POST", "/auth/login", "2.2.2.2", "8.8.8.8").getStatus());
    }

    @Test
    void authenticatedUser_isLimitedByUserNotIp() throws Exception {
        RateLimitFilter filter = filter(true);
        authenticate(UUID.randomUUID());

        call(filter, "GET", "/orders", "1.1.1.1");
        call(filter, "GET", "/orders", "2.2.2.2");

        assertEquals(429, call(filter, "GET", "/orders", "3.3.3.3").getStatus());
    }

    @Test
    void authEndpoints_haveTheirOwnStricterLimitByIp() throws Exception {
        RateLimitFilter filter = filter(true);

        assertEquals(200, call(filter, "POST", "/auth/login", "1.1.1.1").getStatus());
        assertEquals(429, call(filter, "POST", "/auth/login", "1.1.1.1").getStatus());
        assertEquals(200, call(filter, "GET", "/product/all", "1.1.1.1").getStatus());
    }

    @Test
    void encodedPath_countsInTheSameLimit() throws Exception {
        RateLimitFilter filter = filter(true);
        String orderId = UUID.randomUUID().toString();

        assertEquals(200, call(filter, "POST", "/auth/login", "1.1.1.1").getStatus());
        assertEquals(429, call(filter, "POST", "/%61uth/login", "1.1.1.1").getStatus());
        assertEquals(200, call(filter, "POST", "/orders/" + orderId + "/payments", "1.1.1.1").getStatus());
        assertEquals(429, call(filter, "POST", "/orders/" + orderId + "/p%61yments", "1.1.1.1").getStatus());
    }

    @Test
    void refreshEndpoint_doesNotUseUpTheLoginAttempts() throws Exception {
        RateLimitFilter filter = filter(true);

        assertEquals(200, call(filter, "POST", "/auth/refresh", "1.1.1.1").getStatus());
        assertEquals(200, call(filter, "POST", "/auth/refresh", "1.1.1.1").getStatus());
        assertEquals(429, call(filter, "POST", "/auth/refresh", "1.1.1.1").getStatus());
        assertEquals(200, call(filter, "POST", "/auth/login", "1.1.1.1").getStatus());
    }

    @Test
    void paymentEndpoints_haveTheirOwnLimit() throws Exception {
        RateLimitFilter filter = filter(true);
        authenticate(UUID.randomUUID());
        String path = "/orders/" + UUID.randomUUID() + "/payments";

        assertEquals(200, call(filter, "POST", path, "1.1.1.1").getStatus());
        assertEquals(429, call(filter, "POST", path, "1.1.1.1").getStatus());
        assertEquals(200, call(filter, "GET", "/orders", "1.1.1.1").getStatus());
    }

    @Test
    void actuatorEndpoints_areNeverLimited() throws Exception {
        RateLimitFilter filter = filter(true);

        for (int i = 0; i < 10; i++) {
            assertEquals(200, call(filter, "GET", "/actuator/health", "1.1.1.1").getStatus());
        }
    }

    @Test
    void disabled_neverBlocks() throws Exception {
        RateLimitFilter filter = filter(false);

        for (int i = 0; i < 10; i++) {
            assertEquals(200, call(filter, "POST", "/auth/login", "1.1.1.1").getStatus());
        }
    }
}
