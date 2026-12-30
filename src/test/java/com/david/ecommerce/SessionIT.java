package com.david.ecommerce;

import com.david.ecommerce.domain.ports.in.security.SessionUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SessionIT extends IntegrationTestSupport {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private SessionUseCase sessionService;

    private String email;
    private UUID userId;

    @BeforeEach
    void setUp() throws Exception {
        email = registerCustomer();
        userId = jdbcTemplate.queryForObject("select id from users where email = ?", UUID.class, email);
    }

    @Test
    void refresh_returnsNewTokensOfTheSameUser() throws Exception {
        String refreshToken = openSession();

        ResultActions renewed = refresh(refreshToken).andExpect(status().isOk());

        perform(get("/users/me"), read(renewed, "$.accessToken"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value(email));
        String newRefreshToken = read(renewed, "$.refreshToken");
        assertThat(newRefreshToken).isNotEqualTo(refreshToken);
        refresh(newRefreshToken).andExpect(status().isOk());
    }

    @Test
    void refresh_unknownToken_returns401() throws Exception {
        refresh("unknown-token")
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.message").value("Invalid refresh token"));
    }

    @Test
    void refresh_blankToken_returns400() throws Exception {
        refresh(" ").andExpect(status().isBadRequest());
    }

    @Test
    void refresh_expiredToken_returns401() throws Exception {
        String refreshToken = openSession();
        jdbcTemplate.update("update refresh_tokens set expires_at = now() - interval '1 minute' where user_id = ?", userId);

        refresh(refreshToken).andExpect(status().isUnauthorized());
    }

    @Test
    void refresh_neverExtendsTheSessionBeyondItsMaximum() throws Exception {
        String refreshToken = openSession();
        jdbcTemplate.update("""
            update refresh_tokens set session_started_at = now() - interval '29 days' where user_id = ?
            """, userId);

        String renewed = read(refresh(refreshToken).andExpect(status().isOk()), "$.refreshToken");
        refresh(renewed).andExpect(status().isOk());

        assertThat(jdbcTemplate.queryForObject("""
            select expires_at <= now() + interval '1 day' from refresh_tokens
            where user_id = ? and revoked_at is null
            """, Boolean.class, userId)).isTrue();
    }

    @Test
    void refresh_admin_sessionLastsOneDayAtMost() throws Exception {
        String refreshToken = read(login(ADMIN_EMAIL, PASSWORD), "$.refreshToken");
        refresh(refreshToken).andExpect(status().isOk());

        assertThat(jdbcTemplate.queryForObject("""
            select bool_and(t.expires_at <= t.session_started_at + interval '1 day')
            from refresh_tokens t join users u on u.id = t.user_id where u.email = ?
            """, Boolean.class, ADMIN_EMAIL)).isTrue();
    }

    @Test
    void refresh_customerPromotedToAdmin_followsTheAdminLimit() throws Exception {
        String refreshToken = openSession();
        jdbcTemplate.update("""
            update refresh_tokens set session_started_at = now() - interval '2 days' where user_id = ?
            """, userId);
        jdbcTemplate.update("update users set role = 'ADMIN' where id = ?", userId);

        refresh(refreshToken).andExpect(status().isUnauthorized());
    }

    @Test
    void refresh_deactivatedUser_returns401() throws Exception {
        String refreshToken = openSession();
        perform(delete("/users/{id}", userId), adminToken()).andExpect(status().is2xxSuccessful());

        refresh(refreshToken).andExpect(status().isUnauthorized());
    }

    @Test
    void refresh_usedTokenSentAgainLater_closesAllSessionsOfThatUserOnly() throws Exception {
        String stolenToken = openSession();
        String otherDevice = openSession();
        String currentToken = read(refresh(stolenToken).andExpect(status().isOk()), "$.refreshToken");
        String otherUser = read(login(registerCustomer(), PASSWORD), "$.refreshToken");
        letAMinutePassSinceLastUse();

        refresh(stolenToken).andExpect(status().isUnauthorized());

        refresh(currentToken).andExpect(status().isUnauthorized());
        refresh(otherDevice).andExpect(status().isUnauthorized());
        refresh(otherUser).andExpect(status().isOk());
    }

    @Test
    void refresh_oldTokensAfterClosingAllSessions_doNotCloseTheNewSession() throws Exception {
        String stolenToken = openSession();
        String otherDevice = openSession();
        refresh(stolenToken).andExpect(status().isOk());
        letAMinutePassSinceLastUse();
        refresh(stolenToken).andExpect(status().isUnauthorized());
        String newSession = openSession();
        letAMinutePassSinceLastUse();

        refresh(otherDevice).andExpect(status().isUnauthorized());
        refresh(stolenToken).andExpect(status().isUnauthorized());

        refresh(newSession).andExpect(status().isOk());
    }

    @Test
    void refresh_twiceAtTheSameTime_renewsOnceAndKeepsTheSession() throws Exception {
        String refreshToken = openSession();

        List<MockHttpServletResponse> responses = runAtTheSameTime(
            () -> refresh(refreshToken).andReturn().getResponse());

        assertThat(responses).extracting(MockHttpServletResponse::getStatus).containsExactlyInAnyOrder(200, 401);
        assertThat(activeSessions()).isEqualTo(1);
    }

    @Test
    void deleteExpired_removesOnlyExpiredTokens() throws Exception {
        openSession();
        jdbcTemplate.update("update refresh_tokens set expires_at = now() - interval '1 minute' where user_id = ?", userId);
        String usedToken = openSession();
        refresh(usedToken).andExpect(status().isOk());

        sessionService.deleteExpired();

        assertThat(jdbcTemplate.queryForObject("select count(*) from refresh_tokens where user_id = ?",
            Integer.class, userId)).isEqualTo(2);
        assertThat(activeSessions()).isEqualTo(1);
    }

    private String openSession() throws Exception {
        return read(login(email, PASSWORD).andExpect(status().isOk()), "$.refreshToken");
    }

    private ResultActions refresh(String refreshToken) throws Exception {
        return mockMvc.perform(json(post("/auth/refresh"), """
            {"refreshToken": "%s"}
            """.formatted(refreshToken)));
    }

    private void letAMinutePassSinceLastUse() {
        jdbcTemplate.update("""
            update refresh_tokens set revoked_at = revoked_at - interval '1 minute' where user_id = ?
            """, userId);
    }

    private int activeSessions() {
        return jdbcTemplate.queryForObject(
            "select count(*) from refresh_tokens where user_id = ? and revoked_at is null", Integer.class, userId);
    }
}
