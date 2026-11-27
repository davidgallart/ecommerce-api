package com.david.ecommerce.infrastructure.controller.order.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class OrderRequest {
    @NotNull
    UUID addressId;
}
