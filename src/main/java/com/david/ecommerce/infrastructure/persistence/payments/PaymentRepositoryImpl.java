package com.david.ecommerce.infrastructure.persistence.payments;

import com.david.ecommerce.domain.model.payments.Payment;
import com.david.ecommerce.domain.model.payments.PaymentStatus;
import com.david.ecommerce.domain.ports.out.payments.PaymentRepository;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.payments.PaymentJpaRepository;
import com.david.ecommerce.infrastructure.persistence.mappers.payments.PaymentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PaymentRepositoryImpl implements PaymentRepository {
    private final PaymentJpaRepository paymentRepository;
    private final PaymentMapper paymentMapper;

    @Override
    public void createPayment(Payment payment) {
        paymentRepository.createPayment(payment.getId(), payment.getOrderId(),
            payment.getMethod().name(), payment.getStatus().name(),
            payment.getAmount(), payment.getCurrency(), payment.getCreatedAt());
    }

    @Override
    public Page<Payment> findPaymentsByUserId(UUID userId, Pageable pageable) {
        return paymentRepository.findByOrder_User_Id(userId, pageable)
            .map(paymentMapper::toDomain);
    }

    @Override
    public Page<Payment> findAllPayments(Pageable pageable) {
        return paymentRepository.findAll(pageable)
            .map(paymentMapper::toDomain);
    }

    @Override
    public Optional<Payment> findSuccessfulPaymentByOrderId(UUID orderId) {
        return paymentRepository.findFirstByOrder_IdAndStatus(orderId, PaymentStatus.SUCCESS)
            .map(paymentMapper::toDomain);
    }

    @Override
    public int updateStatus(UUID id, PaymentStatus status) {
        return paymentRepository.updateStatus(id, status.name());
    }
}
