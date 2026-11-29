package com.david.ecommerce.infrastructure.persistence.mappers.cart;

import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.domain.model.money.Money;
import com.david.ecommerce.infrastructure.controller.cart.request.CartItemIDsRequest;
import com.david.ecommerce.infrastructure.controller.cart.request.CartItemRequest;
import com.david.ecommerce.infrastructure.controller.cart.response.CartItemResponse;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.cart.CartItemEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", imports = Money.class)
public interface CartItemMapper {
    List<CartItem> toDomain(List<CartItemEntity> entities);

    CartItem toDomain(CartItemEntity entity);

    CartItem toDomain(CartItemRequest request);

    CartItem toDomain(CartItemIDsRequest request);

    @Mapping(target = "unitPrice", expression = "java(Money.toMajorUnits(item.getUnitPrice(), item.getCurrency()))")
    @Mapping(target = "itemTotal", expression = "java(Money.toMajorUnits(item.lineTotal(), item.getCurrency()))")
    CartItemResponse toResponse(CartItem item);

    List<CartItemResponse> toResponse(List<CartItem> items);
}
