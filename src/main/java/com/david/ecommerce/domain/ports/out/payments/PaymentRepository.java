package com.david.ecommerce.domain.ports.out.payments;

import com.david.ecommerce.domain.model.payments.Payment;
import com.david.ecommerce.domain.model.payments.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository {

    void createPayment(Payment payment);

    Page<Payment> findPaymentsByUserId(UUID userId, Pageable pageable);

    Page<Payment> findAllPayments(Pageable pageable);

    Optional<Payment> findSuccessfulPaymentByOrderId(UUID orderId);

    int updateStatus(UUID id, PaymentStatus status);
}
