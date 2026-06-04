package com.david.ecommerce.infrastructure.persistence.mappers.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.infrastructure.controller.cart.request.CartItemRequest;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.cart.CartEntity;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.cart.CartItemEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CartItemMapper {
    List<CartItem> toDomain(List<CartItemEntity> entities);
    CartItem toDomain(CartItemEntity entity);
    CartItem toDomain(CartItemRequest request);

}
