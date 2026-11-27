package com.david.ecommerce.domain.model.payments;

public record PaymentResult(
    PaymentStatus status,
    String message
) {
}
