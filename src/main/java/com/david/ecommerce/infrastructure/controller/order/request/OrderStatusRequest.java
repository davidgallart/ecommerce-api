package com.david.ecommerce.infrastructure.controller.order.request;

import com.david.ecommerce.domain.model.order.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record OrderStatusRequest(
    @NotNull OrderStatus status
) {
}