package com.david.ecommerce.infrastructure.persistence.mappers.order;

import com.david.ecommerce.domain.model.order.OrderItem;
import com.david.ecommerce.infrastructure.controller.order.response.OrderItemResponse;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.order.OrderItemEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {

    @Mapping(source = "order.id", target = "orderId")
    OrderItem toDomain(OrderItemEntity entity);

    List<OrderItem> toDomain(List<OrderItemEntity> entities);

    @Mapping(source = "productNameSnapshot", target = "productName")
    OrderItemResponse toResponse(OrderItem item);

    List<OrderItemResponse> toResponse(List<OrderItem> items);
}