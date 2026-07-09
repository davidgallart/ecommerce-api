package com.david.ecommerce.domain.ports.in.order;

import com.david.ecommerce.domain.model.order.Order;

import java.util.UUID;

public interface OrderUseCase {

    Order createOrder(UUID userId, UUID addressId);

}
