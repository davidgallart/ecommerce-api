package com.david.ecommerce.infrastructure.controller.payments.response;

import com.david.ecommerce.domain.model.payments.PaymentMethod;
import com.david.ecommerce.domain.model.payments.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
    UUID id,
    UUID orderId,
    PaymentMethod method,
    PaymentStatus status,
    BigDecimal amount,
    String currency,
    Instant createdAt
) {
}
