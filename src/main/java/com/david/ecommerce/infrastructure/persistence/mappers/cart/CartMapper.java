package com.david.ecommerce.infrastructure.persistence.mappers.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.domain.model.money.Money;
import com.david.ecommerce.infrastructure.controller.cart.response.CartResponse;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.cart.CartEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", imports = Money.class)
public interface CartMapper {
    List<Cart> toDomain(List<CartEntity> entities);

    Cart toDomain(CartEntity entity);

    @Mapping(target = "total", expression = "java(Money.toMajorUnits(cart.total(), cart.currency()))")
    @Mapping(target = "currency", expression = "java(cart.currency())")
    CartResponse toResponse(Cart cart);

    List<CartResponse> toResponse(List<Cart> carts);
}
