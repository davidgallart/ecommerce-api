package com.david.ecommerce.application.service.payments;

import com.david.ecommerce.domain.exceptions.BusinessRuleViolationException;
import com.david.ecommerce.domain.exceptions.ConflictException;
import com.david.ecommerce.domain.exceptions.InvalidInputException;
import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.order.Order;
import com.david.ecommerce.domain.model.order.OrderStatus;
import com.david.ecommerce.domain.model.payments.Payment;
import com.david.ecommerce.domain.model.payments.PaymentMethod;
import com.david.ecommerce.domain.model.payments.PaymentResult;
import com.david.ecommerce.domain.model.payments.PaymentStatus;
import com.david.ecommerce.domain.ports.in.order.OrderUseCase;
import com.david.ecommerce.domain.ports.in.payments.PaymentUseCase;
import com.david.ecommerce.domain.ports.out.payments.PaymentGateway;
import com.david.ecommerce.domain.ports.out.payments.PaymentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService implements PaymentUseCase {
    private final PaymentRepository repository;
    private final PaymentGateway paymentGateway;
    private final OrderUseCase orderService;

    private static final Set<String> SORT_FIELDS = Set.of(
        "createdAt",
        "amount",
        "status",
        "method"
    );

    @Override
    @Transactional
    public Payment payOrder(UUID orderId, UUID userId, PaymentMethod method, String cardNumber) {
        if (method == null) {
            throw new InvalidInputException("Payment method is required");
        }
        if (method == PaymentMethod.CARD) {
            if (cardNumber == null || cardNumber.isBlank()) {
                throw new InvalidInputException("Card number is required");
            }
            if (!cardNumber.replaceAll("[\\s-]", "").matches("\\d{13,19}")) {
                throw new InvalidInputException("Invalid card number: it must contain between 13 and 19 digits");
            }
        }

        Order order = orderService.lockOrderForUser(orderId, userId);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BusinessRuleViolationException("Order cannot be paid in status " + order.getStatus());
        }
        if (repository.findSuccessfulPaymentByOrderId(orderId).isPresent()) {
            throw new ConflictException("Order is already paid");
        }

        PaymentResult result = paymentGateway.charge(order.getTotalAmount(), order.getCurrency(), method, cardNumber);
        PaymentStatus status = result.status() == PaymentStatus.SUCCESS ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;

        Payment payment = new Payment(UUID.randomUUID(), orderId, method, status,
            order.getTotalAmount(), order.getCurrency(), Instant.now());
        repository.createPayment(payment);

        if (status == PaymentStatus.SUCCESS) {
            orderService.updateOrderStatus(orderId, OrderStatus.PAID);
            log.info("Order {} paid with payment {}", orderId, payment.getId());
        } else {
            log.info("Payment {} for order {} failed: {}", payment.getId(), orderId, result.message());
        }

        return payment;
    }

    @Override
    public Page<Payment> findPaymentsByUserId(UUID userId, Pageable pageable) {
        return repository.findPaymentsByUserId(userId, buildSafePageable(pageable));
    }

    @Override
    public Page<Payment> findAllPayments(Pageable pageable) {
        return repository.findAllPayments(buildSafePageable(pageable));
    }

    @Override
    @Transactional
    public Payment refundOrder(UUID orderId) {
        orderService.cancelPaidOrder(orderId);

        Payment payment = repository.findSuccessfulPaymentByOrderId(orderId)
            .orElseThrow(() -> new NotFoundException("No successful payment found for this order"));

        PaymentResult result = paymentGateway.refund(payment.getAmount(), payment.getCurrency());
        if (result.status() != PaymentStatus.REFUNDED) {
            throw new BusinessRuleViolationException("Refund failed: " + result.message());
        }

        repository.updateStatus(payment.getId(), PaymentStatus.REFUNDED);
        payment.setStatus(PaymentStatus.REFUNDED);
        log.info("Payment {} of order {} refunded", payment.getId(), orderId);
        return payment;
    }

    private Pageable buildSafePageable(Pageable pageable) {
        Sort sort = pageable.getSort();
        if (sort.isUnsorted()) {
            return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        Sort.Order order = sort.iterator().next();
        String property = SORT_FIELDS.contains(order.getProperty()) ? order.getProperty() : "createdAt";
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
            Sort.by(order.getDirection(), property));
    }
}
