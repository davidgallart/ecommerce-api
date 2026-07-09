package com.david.ecommerce.application.service.order;

import com.david.ecommerce.domain.model.order.OrderItem;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@AllArgsConstructor
@Setter
public class OrderTotalItems {
    BigDecimal totalAmount;
    List<OrderItem> items;
}
