package com.david.ecommerce.infrastructure.persistence.mappers.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.infrastructure.controller.cart.response.CartResponse;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.cart.CartEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.util.List;

@Mapper(componentModel = "spring")
public interface CartMapper {
    List<Cart> toDomain(List<CartEntity> entities);

    Cart toDomain(CartEntity entity);

    @Mapping(target = "total", expression = "java(calculateTotal(cart))")
    CartResponse toResponse(Cart cart);

    default BigDecimal calculateTotal(Cart cart) {
        if (cart.getItems() == null) {
            return BigDecimal.ZERO;
        }

        return cart.getItems().stream()
            .map(item -> item.getUnitPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    List<CartResponse> toResponse(List<Cart> carts);

}
