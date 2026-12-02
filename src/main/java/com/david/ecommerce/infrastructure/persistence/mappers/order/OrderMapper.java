package com.david.ecommerce.infrastructure.persistence.mappers.order;

import com.david.ecommerce.domain.model.address.Address;
import com.david.ecommerce.domain.model.money.Money;
import com.david.ecommerce.domain.model.order.Order;
import com.david.ecommerce.infrastructure.controller.order.response.OrderItemResponse;
import com.david.ecommerce.infrastructure.controller.order.response.OrderResponse;
import com.david.ecommerce.infrastructure.controller.order.response.ShippingAddressResponse;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.order.OrderEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {OrderItemMapper.class, ShippingAddressJsonMapper.class}, imports = Money.class)
public interface OrderMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "shippingAddressSnapshot", target = "shippingAddress")
    Order toDomain(OrderEntity entity);

    // Listado: no carga items (relacion lazy) para evitar LazyInitializationException
    // y no duplicar la paginacion a memoria. El detalle (toDomain) si los trae via @EntityGraph.
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "shippingAddressSnapshot", target = "shippingAddress")
    @Mapping(target = "items", expression = "java(java.util.List.of())")
    Order toSummaryDomain(OrderEntity entity);

    @Mapping(target = "totalAmount", expression = "java(Money.toMajorUnits(order.getTotalAmount(), order.getCurrency()))")
    @Mapping(target = "items", expression = "java(toItemResponses(order))")
    OrderResponse toResponse(Order order);

    List<OrderResponse> toResponse(List<Order> orders);

    ShippingAddressResponse toShippingAddressResponse(Address address);

    default List<OrderItemResponse> toItemResponses(Order order) {
        if (order.getItems() == null) {
            return List.of();
        }
        return order.getItems().stream()
            .map(item -> new OrderItemResponse(
                item.getProductId(),
                item.getProductNameSnapshot(),
                Money.toMajorUnits(item.getUnitPrice(), order.getCurrency()),
                item.getQuantity(),
                Money.toMajorUnits(item.getLineTotal(), order.getCurrency())))
            .toList();
    }
}
