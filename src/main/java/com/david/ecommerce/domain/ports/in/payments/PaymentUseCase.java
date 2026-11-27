package com.david.ecommerce.domain.ports.in.payments;

import com.david.ecommerce.domain.model.payments.Payment;
import com.david.ecommerce.domain.model.payments.PaymentMethod;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface PaymentUseCase {

    Payment payOrder(UUID orderId, UUID userId, PaymentMethod method, String cardNumber);

    Page<Payment> findPaymentsByUserId(UUID userId, Pageable pageable);

    Page<Payment> findAllPayments(Pageable pageable);

    Payment refundOrder(UUID orderId);
}
