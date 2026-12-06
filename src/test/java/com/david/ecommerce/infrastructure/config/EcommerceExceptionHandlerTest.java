package com.david.ecommerce.infrastructure.config;

import com.david.ecommerce.domain.exceptions.BusinessRuleViolationException;
import com.david.ecommerce.domain.exceptions.ConflictException;
import com.david.ecommerce.domain.exceptions.InvalidCredentialsException;
import com.david.ecommerce.domain.exceptions.InvalidInputException;
import com.david.ecommerce.domain.exceptions.NotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class EcommerceExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
            .setControllerAdvice(new EcommerceExceptionHandler())
            .build();
    }

    @Test
    void notFound_returns404() throws Exception {
        mockMvc.perform(get("/test/not-found"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.error").value("Not Found"))
            .andExpect(jsonPath("$.message").value("Order not found"))
            .andExpect(jsonPath("$.path").value("/test/not-found"))
            .andExpect(jsonPath("$.timestamp").exists())
            .andExpect(jsonPath("$.errors").doesNotExist());
    }

    @Test
    void conflict_returns409() throws Exception {
        mockMvc.perform(get("/test/conflict"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value("Email already in use"));
    }

    @Test
    void businessRule_returns422() throws Exception {
        mockMvc.perform(get("/test/business"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.message").value("Cart is empty"));
    }

    @Test
    void invalidInput_returns400() throws Exception {
        mockMvc.perform(get("/test/invalid-input"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Card number is required"));
    }

    @Test
    void invalidCredentials_returns401() throws Exception {
        mockMvc.perform(get("/test/credentials"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.message").value("Invalid credentials"));
    }

    @Test
    void accessDenied_returns403() throws Exception {
        mockMvc.perform(get("/test/forbidden"))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void beanValidation_returns400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/test/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"quantity\":0}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Validation failed"))
            .andExpect(jsonPath("$.errors", hasSize(2)))
            .andExpect(jsonPath("$.errors[?(@.field == 'name')]").exists())
            .andExpect(jsonPath("$.errors[?(@.field == 'quantity')]").exists());
    }

    @Test
    void malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/test/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{not json"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Malformed request body"));
    }

    @Test
    void invalidUuidInPath_returns400() throws Exception {
        mockMvc.perform(get("/test/uuid/not-a-uuid"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Invalid value for parameter 'id'"));
    }

    @Test
    void dataIntegrity_returns409WithoutInternalDetails() throws Exception {
        mockMvc.perform(get("/test/integrity"))
            .andExpect(status().isConflict())
            .andExpect(content().string(not(containsString("products_sku_key"))));
    }

    @Test
    void unexpected_returns500WithoutInternalDetails() throws Exception {
        mockMvc.perform(get("/test/unexpected"))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.message").value("Internal server error"))
            .andExpect(content().string(not(containsString("secret detail"))));
    }

    @Test
    void clientDisconnected_isNotReportedAsError() throws Exception {
        mockMvc.perform(get("/test/disconnected"))
            .andExpect(status().isOk())
            .andExpect(content().string(""));
    }

    record TestBody(@NotBlank String name, @Min(1) int quantity) {
    }

    @RestController
    static class TestController {

        @GetMapping("/test/not-found")
        void notFound() {
            throw new NotFoundException("Order not found");
        }

        @GetMapping("/test/conflict")
        void conflict() {
            throw new ConflictException("Email already in use");
        }

        @GetMapping("/test/business")
        void business() {
            throw new BusinessRuleViolationException("Cart is empty");
        }

        @GetMapping("/test/invalid-input")
        void invalidInput() {
            throw new InvalidInputException("Card number is required");
        }

        @GetMapping("/test/credentials")
        void credentials() {
            throw new InvalidCredentialsException();
        }

        @GetMapping("/test/forbidden")
        void forbidden() {
            throw new AccessDeniedException("Access Denied");
        }

        @PostMapping("/test/validate")
        void validate(@Valid @RequestBody TestBody body) {
        }

        @GetMapping("/test/uuid/{id}")
        void uuid(@PathVariable UUID id) {
        }

        @GetMapping("/test/integrity")
        void integrity() {
            throw new DataIntegrityViolationException("duplicate key value violates unique constraint \"products_sku_key\"");
        }

        @GetMapping("/test/unexpected")
        void unexpected() {
            throw new IllegalStateException("secret detail");
        }

        @GetMapping("/test/disconnected")
        void disconnected() throws AsyncRequestNotUsableException {
            throw new AsyncRequestNotUsableException("Broken pipe");
        }
    }
}
