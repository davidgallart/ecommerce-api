package com.david.ecommerce;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CheckoutFlowIT extends IntegrationTestSupport {

    private static final int INITIAL_STOCK = 5;

    private String adminToken;
    private String customerToken;
    private String productId;

    @BeforeEach
    void setUp() throws Exception {
        adminToken = adminToken();
        customerToken = tokenOf(registerCustomer());
        productId = createProduct(adminToken, createCategory(adminToken), "Shirt", "19.99", INITIAL_STOCK, true);
    }

    @Test
    void checkout_createsPendingOrderTakesStockAndEmptiesCart() throws Exception {
        String orderId = checkout(2);

        findOrder(orderId)
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andExpect(jsonPath("$.totalAmount").value(39.98))
            .andExpect(jsonPath("$.currency").value("EUR"))
            .andExpect(jsonPath("$.items[0].productName").value("Shirt"))
            .andExpect(jsonPath("$.items[0].quantity").value(2))
            .andExpect(jsonPath("$.items[0].lineTotal").value(39.98));
        expectStock(INITIAL_STOCK - 2);
        perform(get("/cart/items"), customerToken).andExpect(jsonPath("$.items", empty()));
    }

    @Test
    void checkout_keepsCopyOfShippingAddress() throws Exception {
        findOrder(checkout(1))
            .andExpect(jsonPath("$.shippingAddress.fullName").value("Ana García"))
            .andExpect(jsonPath("$.shippingAddress.street").value("Calle Mayor 1"))
            .andExpect(jsonPath("$.shippingAddress.city").value("València"))
            .andExpect(jsonPath("$.shippingAddress.postalCode").value("46001"))
            .andExpect(jsonPath("$.shippingAddress.country").value("España"))
            .andExpect(jsonPath("$.shippingAddress.phone").value("600000000"));
    }

    @Test
    void payAndRefund_updateOrderAndRestoreStock() throws Exception {
        String orderId = checkout(2);

        pay(orderId, "4111111111111111")
            .andExpect(jsonPath("$.status").value("SUCCESS"))
            .andExpect(jsonPath("$.amount").value(39.98));
        findOrder(orderId).andExpect(jsonPath("$.status").value("PAID"));

        perform(post("/orders/{id}/refund", orderId), adminToken)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("REFUNDED"));
        findOrder(orderId).andExpect(jsonPath("$.status").value("CANCELLED"));
        expectStock(INITIAL_STOCK);
    }

    @Test
    void pay_declinedCard_keepsOrderPending() throws Exception {
        String orderId = checkout(1);

        pay(orderId, "4111111111110000").andExpect(jsonPath("$.status").value("FAILED"));

        findOrder(orderId).andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void findOrder_ofAnotherCustomer_returns404() throws Exception {
        String orderId = checkout(1);

        perform(get("/orders/{id}", orderId), tokenOf(registerCustomer())).andExpect(status().isNotFound());
    }

    private String checkout(int quantity) throws Exception {
        String addressId = read(perform(json(post("/address"), """
            {"fullName": "Ana García", "street": "Calle Mayor 1", "city": "València", "postalCode": "46001",
             "country": "España", "phone": "600000000", "isDefault": true}
            """), customerToken).andExpect(status().isCreated()), "$.id");
        perform(json(post("/cart/items"), """
            {"productId": "%s", "quantity": %d}
            """.formatted(productId, quantity)), customerToken).andExpect(status().isCreated());
        return read(perform(json(post("/orders/checkout"), """
            {"addressId": "%s"}
            """.formatted(addressId)), customerToken).andExpect(status().isOk()), "$.id");
    }

    private ResultActions pay(String orderId, String cardNumber) throws Exception {
        return perform(json(post("/orders/{id}/payments", orderId), """
            {"method": "CARD", "cardNumber": "%s"}
            """.formatted(cardNumber)), customerToken).andExpect(status().isOk());
    }

    private ResultActions findOrder(String orderId) throws Exception {
        return perform(get("/orders/{id}", orderId), customerToken).andExpect(status().isOk());
    }

    private void expectStock(int stock) throws Exception {
        mockMvc.perform(get("/product/{id}", productId)).andExpect(jsonPath("$.stock").value(stock));
    }
}
