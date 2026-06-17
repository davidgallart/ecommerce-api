package com.david.ecommerce.infrastructure.persistence.mappers.cart;

import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.infrastructure.controller.cart.request.CartItemIDsRequest;
import com.david.ecommerce.infrastructure.controller.cart.request.CartItemRequest;
import com.david.ecommerce.infrastructure.controller.cart.response.CartItemResponse;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.cart.CartItemEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.util.List;

@Mapper(componentModel = "spring")
public interface CartItemMapper {
    List<CartItem> toDomain(List<CartItemEntity> entities);

    CartItem toDomain(CartItemEntity entity);

    CartItem toDomain(CartItemRequest request);

    CartItem toDomain(CartItemIDsRequest request);


    @Mapping(target = "itemTotal", expression = "java(calculateLineTotal(item))")
    CartItemResponse toResponse(CartItem item);

    List<CartItemResponse> toResponse(List<CartItem> items);

    default BigDecimal calculateLineTotal(CartItem item) {
        if (item == null || item.getUnitPrice() == null || item.getQuantity() == null) {
            return BigDecimal.ZERO;
        }

        return item.getUnitPrice()
            .multiply(BigDecimal.valueOf(item.getQuantity()));
    }


}
