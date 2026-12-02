package com.david.ecommerce.infrastructure.persistence.jpa.repository.payments;

import com.david.ecommerce.domain.model.payments.PaymentStatus;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.payments.PaymentEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface PaymentJpaRepository extends JpaRepository<PaymentEntity, UUID> {
    String CREATE_PAYMENT = """
        INSERT INTO payments (
            id,
            order_id,
            method,
            status,
            amount,
            currency,
            created_at
        ) VALUES (
            :id,
            :orderId,
            :method,
            :status,
            :amount,
            :currency,
            :createdAt
        );
        """;

    String UPDATE_STATUS = """
        UPDATE payments
        SET status = :status
        WHERE id = :id
        """;

    @Query(value = CREATE_PAYMENT, nativeQuery = true)
    @Modifying(flushAutomatically = true)
    @Transactional
    void createPayment(@Param("id") UUID id, @Param("orderId") UUID orderId,
                       @Param("method") String method, @Param("status") String status,
                       @Param("amount") Long amount, @Param("currency") String currency,
                       @Param("createdAt") Instant createdAt);

    @Query(value = UPDATE_STATUS, nativeQuery = true)
    @Modifying
    @Transactional
    int updateStatus(@Param("id") UUID id, @Param("status") String status);

    Page<PaymentEntity> findByOrder_User_Id(UUID userId, Pageable pageable);

    Optional<PaymentEntity> findFirstByOrder_IdAndStatus(UUID orderId, PaymentStatus status);
}
