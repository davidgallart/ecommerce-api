package com.david.ecommerce;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SecurityIT extends IntegrationTestSupport {

    @Test
    void login_validCredentials_returnsTokenOfThatUser() throws Exception {
        String email = registerCustomer();

        perform(get("/users/me"), tokenOf(email))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value(email))
            .andExpect(jsonPath("$.role").value("CUSTOMER"));
    }

    @Test
    void login_wrongPassword_returns401() throws Exception {
        login(registerCustomer(), "wrong-password")
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.message").value("Invalid credentials"));
    }

    @Test
    void protectedEndpoint_withoutToken_returns401AsJson() throws Exception {
        String timestamp = read(mockMvc.perform(get("/cart/items"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.status").value(401))
            .andExpect(jsonPath("$.path").value("/cart/items"))
            .andExpect(jsonPath("$.errors").doesNotExist()), "$.timestamp");

        assertThat(Instant.parse(timestamp)).isBeforeOrEqualTo(Instant.now());
    }

    @Test
    void protectedEndpoint_tokenWithInvalidSignature_returns401() throws Exception {
        String token = adminToken();
        String unsigned = token.substring(0, token.lastIndexOf('.') + 1);

        perform(get("/cart/items"), unsigned + "invalid-signature").andExpect(status().isUnauthorized());
    }

    @Test
    void adminEndpoints_customer_returns403() throws Exception {
        String token = tokenOf(registerCustomer());

        perform(get("/users/all"), token)
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.status").value(403));
        perform(get("/product/admin/all"), token).andExpect(status().isForbidden());
        perform(json(post("/category/create"), """
            {"name": "Forbidden", "slug": "forbidden", "active": true}
            """), token).andExpect(status().isForbidden());
    }

    @Test
    void adminEndpoints_admin_returns200() throws Exception {
        String token = adminToken();

        perform(get("/users/all"), token).andExpect(status().isOk());
        perform(get("/product/admin/all"), token).andExpect(status().isOk());
    }

    @Test
    void inactiveProduct_isHiddenFromPublicButVisibleToAdmin() throws Exception {
        String token = adminToken();
        String id = createProduct(token, createCategory(token), "Hidden", "10.00", 1, false);

        mockMvc.perform(get("/product/{id}", id)).andExpect(status().isNotFound());
        mockMvc.perform(get("/product/admin/{id}", id)).andExpect(status().isUnauthorized());
        perform(get("/product/admin/{id}", id), token).andExpect(status().isOk());
    }

    @Test
    void deactivatedUser_tokenStopsWorking() throws Exception {
        String token = tokenOf(registerCustomer());
        String id = read(perform(get("/users/me"), token).andExpect(status().isOk()), "$.id");

        perform(delete("/users/{id}", id), adminToken()).andExpect(status().isNoContent());

        perform(get("/users/me"), token).andExpect(status().isUnauthorized());
    }

    @Test
    void publicEndpoints_withoutToken_return200() throws Exception {
        mockMvc.perform(get("/product/all")).andExpect(status().isOk());
        mockMvc.perform(get("/category/all")).andExpect(status().isOk());
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }
}
