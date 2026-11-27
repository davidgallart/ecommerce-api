package com.david.ecommerce.infrastructure.controller.payments.request;

import com.david.ecommerce.domain.model.payments.PaymentMethod;
import jakarta.validation.constraints.NotNull;

public record PaymentRequest(
    @NotNull PaymentMethod method,
    String cardNumber
) {
}
