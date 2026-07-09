package com.david.ecommerce.infrastructure.controller.order;

import com.david.ecommerce.domain.model.order.Order;
import com.david.ecommerce.domain.ports.in.order.OrderUseCase;
import com.david.ecommerce.infrastructure.controller.order.request.OrderRequest;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.users.UsersEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderUseCase service;

    @PostMapping("/checkout")
    public ResponseEntity<Order> checkout(@AuthenticationPrincipal UsersEntity user, @RequestBody OrderRequest request) {
        return ResponseEntity.ok(service.createOrder(user.getId(), request.getAddressId()));
    }

}

