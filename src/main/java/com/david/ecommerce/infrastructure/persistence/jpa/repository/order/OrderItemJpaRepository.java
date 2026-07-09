package com.david.ecommerce.infrastructure.persistence.jpa.repository.order;

import com.david.ecommerce.infrastructure.persistence.jpa.entity.order.OrderItemEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.UUID;

public interface OrderItemJpaRepository extends JpaRepository<OrderItemEntity, UUID> {
    String CREATE_ITEMS = """
        INSERT INTO order_items (
            id,
            order_id,
            product_id,
            product_name_snapshot,
            unit_price,
            quantity,
            line_total
        ) VALUES (
            :id,
            :orderId,
            :productId,
            :productNameSnapshot,
            :unitPrice,
            :quantity,
            :lineTotal
        );
        """;


    @Query(value = CREATE_ITEMS, nativeQuery = true)
    @Modifying
    @Transactional
    void createOrderItems(@Param("id") UUID id, @Param("orderId") UUID orderId,
                         @Param("productId") UUID productId, @Param("productNameSnapshot") String productNameSnapshot,
                         @Param("unitPrice") BigDecimal unitPrice, @Param("quantity") Integer quantity,
                         @Param("lineTotal") BigDecimal lineTotal);
}
