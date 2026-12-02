package com.david.ecommerce.domain.model.order;

import com.david.ecommerce.domain.model.address.Address;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

    private Long totalAmount;

    private String currency;

    private Address shippingAddress;

    private List<OrderItem> items;

    private Instant createdAt;

    private Instant updatedAt;
}
