package com.david.ecommerce.infrastructure.controller.order.request;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class OrderRequest {
    UUID addressId;
}
