package com.david.ecommerce;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProductSearchIT extends IntegrationTestSupport {

    private int categoryId;

    @BeforeEach
    void setUp() throws Exception {
        String token = adminToken();
        categoryId = createCategory(token);
        createProduct(token, categoryId, "Red shirt", "19.99", 5, true);
        createProduct(token, categoryId, "Blue shirt", "9.50", 3, true);
        createProduct(token, categoryId, "Green hat", "30.00", 1, true);
        createProduct(token, categoryId, "Old shirt", "1.00", 1, false);
        createProduct(token, createCategory(token), "Other category shirt", "5.00", 1, true);
    }

    @Test
    void search_byTerm_ignoresCaseInactiveAndOtherCategories() throws Exception {
        search(inCategory().param("term", "SHIRT"))
            .andExpect(jsonPath("$.content[*].name", contains("Blue shirt", "Red shirt")))
            .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void search_withoutCategory_findsProductsOfAnyCategory() throws Exception {
        String sku = read(search(inCategory().param("term", "hat")), "$.content[0].sku");

        search(get("/product/search").param("term", sku))
            .andExpect(jsonPath("$.content[*].name", contains("Green hat")));
    }

    @Test
    void search_sortsByPriceDescending() throws Exception {
        search(inCategory().param("sort", "price").param("direction", "desc"))
            .andExpect(jsonPath("$.content[*].name", contains("Green hat", "Red shirt", "Blue shirt")));
    }

    @Test
    void search_sortsByCreationDate() throws Exception {
        search(inCategory().param("sort", "createdAt").param("direction", "asc"))
            .andExpect(jsonPath("$.content[*].name", contains("Red shirt", "Blue shirt", "Green hat")));
    }

    @Test
    void search_invalidSortField_returns400() throws Exception {
        mockMvc.perform(inCategory().param("sort", "hack")).andExpect(status().isBadRequest());
    }

    @Test
    void search_paginatesAndCountsAllMatches() throws Exception {
        search(inCategory().param("page", "1").param("size", "2"))
            .andExpect(jsonPath("$.content[*].name", contains("Red shirt")))
            .andExpect(jsonPath("$.totalElements").value(3))
            .andExpect(jsonPath("$.totalPages").value(2))
            .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void search_mapsAllProductFields() throws Exception {
        String createdAt = read(search(inCategory().param("term", "red"))
            .andExpect(jsonPath("$.content[0].id").isNotEmpty())
            .andExpect(jsonPath("$.content[0].price").value(19.99))
            .andExpect(jsonPath("$.content[0].currency").value("EUR"))
            .andExpect(jsonPath("$.content[0].stock").value(5))
            .andExpect(jsonPath("$.content[0].active").value(true))
            .andExpect(jsonPath("$.content[0].categoryId").value(categoryId)), "$.content[0].createdAt");

        assertThat(Instant.parse(createdAt)).isCloseTo(Instant.now(), within(Duration.ofMinutes(5)));
    }

    private MockHttpServletRequestBuilder inCategory() {
        return get("/product/search").param("categoryId", String.valueOf(categoryId));
    }

    private ResultActions search(MockHttpServletRequestBuilder request) throws Exception {
        return mockMvc.perform(request).andExpect(status().isOk());
    }
}
