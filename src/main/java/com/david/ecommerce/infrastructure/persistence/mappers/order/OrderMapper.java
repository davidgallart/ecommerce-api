package com.david.ecommerce.infrastructure.persistence.mappers.order;

import com.david.ecommerce.domain.model.order.Order;
import com.david.ecommerce.infrastructure.controller.order.response.OrderResponse;
import com.david.ecommerce.infrastructure.controller.order.response.ShippingAddressResponse;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.order.OrderEntity;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = OrderItemMapper.class)
public interface OrderMapper {

    @Mapping(source = "user.id", target = "userId")
    Order toDomain(OrderEntity entity);

    // Listado: no carga items (relacion lazy) para evitar LazyInitializationException
    // y no duplicar la paginacion a memoria. El detalle (toDomain) si los trae via @EntityGraph.
    @Mapping(source = "user.id", target = "userId")
    @Mapping(target = "items", expression = "java(java.util.List.of())")
    Order toSummaryDomain(OrderEntity entity);

    @Mapping(target = "shippingAddress", expression = "java(parseAddress(order.getShippingAddressSnapshot()))")
    OrderResponse toResponse(Order order);

    List<OrderResponse> toResponse(List<Order> orders);

    default ShippingAddressResponse parseAddress(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return new ObjectMapper().readValue(json, ShippingAddressResponse.class);
        } catch (Exception e) {
            return null;
        }
    }
}