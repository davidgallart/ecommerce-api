package com.david.ecommerce;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CheckoutFlowIT extends IntegrationTestSupport {

    private static final int INITIAL_STOCK = 5;

    @Autowired
    private JdbcTemplate jdbcTemplate;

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

    @Test
    void checkout_twiceAtTheSameTime_createsOneOrder() throws Exception {
        String addressId = createAddress();
        addToCart(1);

        List<Integer> statuses = runAtTheSameTime(() -> statusOf(requestCheckout(addressId, null)));

        assertThat(statuses).containsExactlyInAnyOrder(200, 422);
        expectOrders(1);
        expectStock(INITIAL_STOCK - 1);
    }

    @Test
    void checkout_twiceAtTheSameTimeWithSameKey_bothReturnTheSameOrder() throws Exception {
        String addressId = createAddress();
        addToCart(1);
        String key = UUID.randomUUID().toString();

        List<String> orderIds = runAtTheSameTime(() -> read(requestCheckout(addressId, key)
            .andExpect(status().isOk()), "$.id"));

        assertThat(orderIds.getFirst()).isEqualTo(orderIds.get(1));
        expectOrders(1);
        expectStock(INITIAL_STOCK - 1);
    }

    @Test
    void checkout_retriedWithSameKey_returnsTheSameOrder() throws Exception {
        String addressId = createAddress();
        addToCart(2);
        String key = UUID.randomUUID().toString();
        String orderId = read(requestCheckout(addressId, key).andExpect(status().isOk()), "$.id");

        requestCheckout(addressId, key)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(orderId))
            .andExpect(jsonPath("$.totalAmount").value(39.98))
            .andExpect(jsonPath("$.items[0].quantity").value(2));

        expectOrders(1);
        expectStock(INITIAL_STOCK - 2);
    }

    @Test
    void checkout_sameKeyFromAnotherCustomer_createsTheirOwnOrder() throws Exception {
        String key = UUID.randomUUID().toString();
        addToCart(1);
        String firstOrderId = read(requestCheckout(createAddress(), key).andExpect(status().isOk()), "$.id");

        customerToken = tokenOf(registerCustomer());
        addToCart(1);
        String secondOrderId = read(requestCheckout(createAddress(), key).andExpect(status().isOk()), "$.id");

        assertThat(secondOrderId).isNotEqualTo(firstOrderId);
        expectOrders(1);
        expectStock(INITIAL_STOCK - 2);
    }

    @Test
    void checkout_twoCustomersWantTheLastUnit_onlyOneGetsIt() throws Exception {
        productId = createProduct(adminToken, createCategory(adminToken), "Last shirt", "19.99", 1, true);

        List<Integer> statuses = runAtTheSameTime(
            newCustomerCheckout(List.of(productId)), newCustomerCheckout(List.of(productId)));

        assertThat(statuses).containsExactlyInAnyOrder(200, 422);
        expectStock(0);
    }

    @Test
    void checkout_sameProductsInOppositeOrder_bothCustomersGetTheirOrder() throws Exception {
        int categoryId = createCategory(adminToken);
        List<String> productIds = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            productIds.add(createProduct(adminToken, categoryId, "Shirt " + i, "19.99", INITIAL_STOCK, true));
        }

        Callable<Integer> firstCheckout = newCustomerCheckout(productIds);
        Callable<Integer> secondCheckout = newCustomerCheckout(productIds.reversed());
        // Without statistics PostgreSQL reads the cart through its index, already sorted, and hides the deadlock
        jdbcTemplate.execute("ANALYZE");

        List<Integer> statuses = runAtTheSameTime(firstCheckout, secondCheckout);

        assertThat(statuses).containsExactly(200, 200);
    }

    @Test
    void pay_twiceAtTheSameTime_chargesOnce() throws Exception {
        String orderId = checkout(1);

        List<Integer> statuses = runAtTheSameTime(() -> statusOf(requestPayment(orderId, "4111111111111111")));

        assertThat(statuses).containsExactlyInAnyOrder(200, 422);
        perform(get("/payments"), customerToken).andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void cancel_twiceAtTheSameTime_restoresStockOnce() throws Exception {
        String orderId = checkout(2);

        List<Integer> statuses = runAtTheSameTime(() -> statusOf(
            perform(json(put("/orders/{id}/status", orderId), """
                {"status": "CANCELLED"}
                """), adminToken)));

        assertThat(statuses).containsOnlyOnce(204).containsAnyOf(409, 422);
        findOrder(orderId).andExpect(jsonPath("$.status").value("CANCELLED"));
        expectStock(INITIAL_STOCK);
    }

    @Test
    void updateProduct_soldWhileTheAdminEdits_keepsTheCurrentStock() throws Exception {
        String editForm = perform(get("/product/admin/{id}", productId), adminToken)
            .andExpect(jsonPath("$.stock").value(INITIAL_STOCK))
            .andReturn().getResponse().getContentAsString();
        checkout(2);

        perform(json(put("/product/{id}", productId), editForm.replace("Shirt", "Blue shirt")), adminToken)
            .andExpect(status().isOk());

        mockMvc.perform(get("/product/{id}", productId)).andExpect(jsonPath("$.name").value("Blue shirt"));
        expectStock(INITIAL_STOCK - 2);
    }

    private String checkout(int quantity) throws Exception {
        String addressId = createAddress();
        addToCart(quantity);
        return read(requestCheckout(addressId, null).andExpect(status().isOk()), "$.id");
    }

    private String createAddress() throws Exception {
        return read(perform(json(post("/address"), """
            {"fullName": "Ana García", "street": "Calle Mayor 1", "city": "València", "postalCode": "46001",
             "country": "España", "phone": "600000000", "isDefault": true}
            """), customerToken).andExpect(status().isCreated()), "$.id");
    }

    private Callable<Integer> newCustomerCheckout(List<String> productIds) throws Exception {
        String token = tokenOf(registerCustomer());
        customerToken = token;
        String addressId = createAddress();
        for (String id : productIds) {
            addToCart(id, 1);
        }
        return () -> statusOf(requestCheckout(addressId, null, token));
    }

    private void addToCart(int quantity) throws Exception {
        addToCart(productId, quantity);
    }

    private void addToCart(String productId, int quantity) throws Exception {
        perform(json(post("/cart/items"), """
            {"productId": "%s", "quantity": %d}
            """.formatted(productId, quantity)), customerToken).andExpect(status().isCreated());
    }

    private ResultActions requestCheckout(String addressId, String idempotencyKey) throws Exception {
        return requestCheckout(addressId, idempotencyKey, customerToken);
    }

    private ResultActions requestCheckout(String addressId, String idempotencyKey, String token) throws Exception {
        MockHttpServletRequestBuilder request = json(post("/orders/checkout"), """
            {"addressId": "%s"}
            """.formatted(addressId));
        if (idempotencyKey != null) {
            request.header("Idempotency-Key", idempotencyKey);
        }
        return perform(request, token);
    }

    private int statusOf(ResultActions result) {
        return result.andReturn().getResponse().getStatus();
    }

    private <T> List<T> runAtTheSameTime(Callable<T> action) throws Exception {
        return runAtTheSameTime(action, action);
    }

    private <T> List<T> runAtTheSameTime(Callable<T> firstAction, Callable<T> secondAction) throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<T> first = executor.submit(() -> {
                start.await();
                return firstAction.call();
            });
            Future<T> second = executor.submit(() -> {
                start.await();
                return secondAction.call();
            });
            start.countDown();
            return List.of(first.get(30, TimeUnit.SECONDS), second.get(30, TimeUnit.SECONDS));
        }
    }

    private ResultActions pay(String orderId, String cardNumber) throws Exception {
        return requestPayment(orderId, cardNumber).andExpect(status().isOk());
    }

    private ResultActions requestPayment(String orderId, String cardNumber) throws Exception {
        return perform(json(post("/orders/{id}/payments", orderId), """
            {"method": "CARD", "cardNumber": "%s"}
            """.formatted(cardNumber)), customerToken);
    }

    private ResultActions findOrder(String orderId) throws Exception {
        return perform(get("/orders/{id}", orderId), customerToken).andExpect(status().isOk());
    }

    private void expectOrders(int count) throws Exception {
        perform(get("/orders"), customerToken).andExpect(jsonPath("$.totalElements").value(count));
    }

    private void expectStock(int stock) throws Exception {
        mockMvc.perform(get("/product/{id}", productId)).andExpect(jsonPath("$.stock").value(stock));
    }
}
