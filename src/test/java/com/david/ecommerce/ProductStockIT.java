package com.david.ecommerce;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProductStockIT extends IntegrationTestSupport {

    private String adminToken;
    private String productId;

    @BeforeEach
    void setUp() throws Exception {
        adminToken = adminToken();
        productId = createProduct(adminToken, createCategory(adminToken), "Shirt", "19.99", 5, true);
    }

    @Test
    void changeStock_addsAndRemovesUnits() throws Exception {
        changeStock(productId, "10", adminToken).andExpect(status().isOk()).andExpect(jsonPath("$.stock").value(15));
        changeStock(productId, "-3", adminToken).andExpect(status().isOk()).andExpect(jsonPath("$.stock").value(12));

        expectStock(12);
    }

    @Test
    void changeStock_belowZero_returns422AndKeepsStock() throws Exception {
        changeStock(productId, "-6", adminToken).andExpect(status().isUnprocessableContent());

        expectStock(5);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "null", "1000001", "-1000001"})
    void changeStock_invalidChange_returns400(String change) throws Exception {
        changeStock(productId, change, adminToken).andExpect(status().isBadRequest());

        expectStock(5);
    }

    @Test
    void changeStock_unknownProduct_returns404() throws Exception {
        changeStock(UUID.randomUUID().toString(), "1", adminToken).andExpect(status().isNotFound());
        changeStock(UUID.randomUUID().toString(), "-1", adminToken).andExpect(status().isNotFound());
    }

    @Test
    void changeStock_customer_returns403() throws Exception {
        changeStock(productId, "10", tokenOf(registerCustomer())).andExpect(status().isForbidden());

        expectStock(5);
    }

    private ResultActions changeStock(String id, String change, String token) throws Exception {
        return perform(json(patch("/product/{id}/stock", id), """
            {"change": %s}
            """.formatted(change)), token);
    }

    private void expectStock(int stock) throws Exception {
        mockMvc.perform(get("/product/{id}", productId)).andExpect(jsonPath("$.stock").value(stock));
    }
}
