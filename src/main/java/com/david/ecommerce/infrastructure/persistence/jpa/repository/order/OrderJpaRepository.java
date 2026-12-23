package com.david.ecommerce.infrastructure.persistence.jpa.repository.order;

import com.david.ecommerce.infrastructure.persistence.jpa.entity.order.OrderEntity;
import jakarta.persistence.LockModeType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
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
            idempotency_key,
            created_at,
            updated_at
        ) VALUES (
            :id,
            :userId,
            :status,
            :totalAmount,
            :currency,
            CAST(:shippingAddressSnapshot AS jsonb),
            :idempotencyKey,
            :createdAt,
            :updatedAt
        );
        """;

    String UPDATE_STATUS = """
        UPDATE orders
        SET status = :status,
            updated_at = :updatedAt
        WHERE id = :id
          AND status = :currentStatus
        """;

    @Query(value = CREATE_ORDER, nativeQuery = true)
    @Modifying(flushAutomatically = true)
    @Transactional
    void createOrder(@Param("id") UUID id, @Param("userId") UUID userId,
                    @Param("status") String status, @Param("totalAmount") Long totalAmount,
                    @Param("currency") String currency, @Param("shippingAddressSnapshot") String shippingAddressSnapshot,
                    @Param("idempotencyKey") String idempotencyKey,
                    @Param("createdAt") Instant createdAt, @Param("updatedAt") Instant updatedAt);

    @Modifying
    @Transactional
    @Query(value = UPDATE_STATUS, nativeQuery = true)
    int updateStatus(@Param("id") UUID id, @Param("currentStatus") String currentStatus,
                     @Param("status") String status, @Param("updatedAt") Instant updatedAt);

    Page<OrderEntity> findByUserId(UUID userId, Pageable pageable);

    @EntityGraph(attributePaths = "items")
    @Query("select o from OrderEntity o where o.id = :id")
    Optional<OrderEntity> findByIdWithItems(@Param("id") UUID id);

    @EntityGraph(attributePaths = "items")
    @Query("select o from OrderEntity o where o.user.id = :userId and o.idempotencyKey = :idempotencyKey")
    Optional<OrderEntity> findByIdempotencyKey(@Param("userId") UUID userId, @Param("idempotencyKey") String idempotencyKey);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from OrderEntity o where o.id = :id")
    Optional<OrderEntity> findByIdForUpdate(@Param("id") UUID id);
}