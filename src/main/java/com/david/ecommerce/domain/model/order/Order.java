package com.david.ecommerce.domain.model.order;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    private UUID id;

    private UUID userId;

    private OrderStatus status;

    private BigDecimal totalAmount;

    private String currency;

    private String shippingAddressSnapshot;

    private List<OrderItem> items;

    private Instant createdAt;

    private Instant updatedAt;
}
