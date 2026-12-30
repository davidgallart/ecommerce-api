package com.david.ecommerce;

import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
    "app.security.jwt.secret=integration-test-secret-key-with-at-least-32-chars",
    "app.security.jwt.exp-minutes=60",
    "app.registration.enabled=true",
    "app.seed.admin-email=" + IntegrationTestSupport.ADMIN_EMAIL,
    "app.seed.admin-password=" + IntegrationTestSupport.PASSWORD,
    "app.seed.demo-users=false",
    "app.rate-limit.enabled=false"
})
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
abstract class IntegrationTestSupport {

    static final String ADMIN_EMAIL = "admin@test.local";
    static final String PASSWORD = "integration-password";

    @Autowired
    protected MockMvc mockMvc;

    protected ResultActions perform(MockHttpServletRequestBuilder request, String token) throws Exception {
        return mockMvc.perform(request.header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    protected ResultActions login(String email, String password) throws Exception {
        return mockMvc.perform(json(post("/auth/login"), """
            {"email": "%s", "password": "%s"}
            """.formatted(email, password)));
    }

    protected String adminToken() throws Exception {
        return tokenOf(ADMIN_EMAIL);
    }

    protected String tokenOf(String email) throws Exception {
        return read(login(email, PASSWORD).andExpect(status().isOk()), "$.accessToken");
    }

    protected String registerCustomer() throws Exception {
        String email = "customer-" + UUID.randomUUID() + "@test.local";
        mockMvc.perform(json(post("/auth/register"), """
            {"email": "%s", "password": "%s", "firstName": "Ana", "lastName": "García"}
            """.formatted(email, PASSWORD))).andExpect(status().isCreated());
        return email;
    }

    protected int createCategory(String adminToken) throws Exception {
        String unique = UUID.randomUUID().toString();
        return read(perform(json(post("/category/create"), """
            {"name": "Category %1$s", "slug": "category-%1$s", "active": true}
            """.formatted(unique)), adminToken).andExpect(status().isCreated()), "$.id");
    }

    protected String createProduct(String adminToken, int categoryId, String name, String price,
                                   int stock, boolean active) throws Exception {
        String unique = UUID.randomUUID().toString();
        return read(perform(json(post("/product/create"), """
            {"name": "%s", "slug": "slug-%s", "description": "Test product", "price": %s, "currency": "EUR",
             "stock": %d, "sku": "SKU-%s", "active": %b, "categoryId": %d}
            """.formatted(name, unique, price, stock, unique, active, categoryId)), adminToken)
            .andExpect(status().isCreated()), "$.id");
    }

    protected static int statusOf(ResultActions result) {
        return result.andReturn().getResponse().getStatus();
    }

    protected static <T> List<T> runAtTheSameTime(Callable<T> action) throws Exception {
        return runAtTheSameTime(action, action);
    }

    protected static <T> List<T> runAtTheSameTime(Callable<T> firstAction, Callable<T> secondAction) throws Exception {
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

    protected static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    protected static <T> T read(ResultActions result, String path) throws Exception {
        return JsonPath.read(result.andReturn().getResponse().getContentAsString(), path);
    }
}
