package com.david.ecommerce.infrastructure.persistence.jpa.repository.order;

import com.david.ecommerce.infrastructure.persistence.jpa.entity.order.OrderEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public interface OrderJpaRepository extends JpaRepository<OrderEntity, UUID> {
    String CREATE_ORDER = """
        INSERT INTO orders (
            id,
            user_id,
            status,
            total_amount,
            currency,
            shipping_address_snapshot,
            created_at
        ) VALUES (
            :id,
            :userId,
            :status,
            :totalAmount,
            :currency,
            CAST(:shippingAddressSnapshot AS jsonb),
            :createdAt
        );
        """;


    @Query(value = CREATE_ORDER, nativeQuery = true)
    @Modifying(flushAutomatically = true)
    @Transactional
    void createOrder(@Param("id") UUID id, @Param("userId") UUID userId,
                    @Param("status") String status, @Param("totalAmount") BigDecimal totalAmount,
                    @Param("currency") String currency, @Param("shippingAddressSnapshot") String shippingAddressSnapshot,
                    @Param("createdAt") Instant createdAt);
}
