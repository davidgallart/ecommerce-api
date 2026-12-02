package com.david.ecommerce.application.service.payments;

import com.david.ecommerce.domain.exceptions.BusinessRuleViolationException;
import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.order.Order;
import com.david.ecommerce.domain.model.order.OrderStatus;
import com.david.ecommerce.domain.model.payments.Payment;
import com.david.ecommerce.domain.model.payments.PaymentMethod;
import com.david.ecommerce.domain.model.payments.PaymentResult;
import com.david.ecommerce.domain.model.payments.PaymentStatus;
import com.david.ecommerce.domain.ports.in.order.OrderUseCase;
import com.david.ecommerce.domain.ports.out.payments.PaymentGateway;
import com.david.ecommerce.domain.ports.out.payments.PaymentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository repository;

    @Mock
    private PaymentGateway paymentGateway;

    @Mock
    private OrderUseCase orderService;

    @InjectMocks
    private PaymentService service;

    private final UUID userId = UUID.randomUUID();
    private final UUID orderId = UUID.randomUUID();
    private final Long total = 4990L;
    private final String card = "4111111111111111";

    private Order buildOrder(OrderStatus status) {
        return new Order(orderId, userId, status, total, "EUR", null, List.of(), Instant.now(), Instant.now());
    }

    @Test
    void payOrder_success_createsPaymentAndMarksOrderPaid() {
        when(orderService.lockOrderForUser(orderId, userId)).thenReturn(buildOrder(OrderStatus.PENDING));
        when(repository.findSuccessfulPaymentByOrderId(orderId)).thenReturn(Optional.empty());
        when(paymentGateway.charge(total, "EUR", PaymentMethod.CARD, card))
            .thenReturn(new PaymentResult(PaymentStatus.SUCCESS, "ok"));

        Payment payment = service.payOrder(orderId, userId, PaymentMethod.CARD, card);

        ArgumentCaptor<Payment> captor = ArgumentCaptor.forClass(Payment.class);
        verify(repository).createPayment(captor.capture());
        assertEquals(PaymentStatus.SUCCESS, captor.getValue().getStatus());
        assertEquals(total, captor.getValue().getAmount());
        assertEquals(orderId, captor.getValue().getOrderId());
        assertEquals(PaymentStatus.SUCCESS, payment.getStatus());
        verify(orderService).updateOrderStatus(orderId, OrderStatus.PAID);
    }

    @Test
    void payOrder_declined_savesFailedPaymentAndKeepsOrderPending() {
        when(orderService.lockOrderForUser(orderId, userId)).thenReturn(buildOrder(OrderStatus.PENDING));
        when(repository.findSuccessfulPaymentByOrderId(orderId)).thenReturn(Optional.empty());
        when(paymentGateway.charge(any(), anyString(), any(), any()))
            .thenReturn(new PaymentResult(PaymentStatus.FAILED, "Card declined"));

        Payment payment = service.payOrder(orderId, userId, PaymentMethod.CARD, "4111111111110000");

        assertEquals(PaymentStatus.FAILED, payment.getStatus());
        verify(repository).createPayment(any(Payment.class));
        verify(orderService, never()).updateOrderStatus(any(), any());
    }

    @Test
    void payOrder_orderNotPending_throws() {
        when(orderService.lockOrderForUser(orderId, userId)).thenReturn(buildOrder(OrderStatus.PAID));

        assertThrows(RuntimeException.class,
            () -> service.payOrder(orderId, userId, PaymentMethod.PAYPAL, null));
        verifyNoInteractions(paymentGateway);
        verify(repository, never()).createPayment(any());
    }

    @Test
    void payOrder_alreadyPaid_throws() {
        when(orderService.lockOrderForUser(orderId, userId)).thenReturn(buildOrder(OrderStatus.PENDING));
        when(repository.findSuccessfulPaymentByOrderId(orderId)).thenReturn(Optional.of(new Payment()));

        assertThrows(RuntimeException.class,
            () -> service.payOrder(orderId, userId, PaymentMethod.PAYPAL, null));
        verifyNoInteractions(paymentGateway);
    }

    @Test
    void payOrder_cardWithoutNumber_throws() {
        assertThrows(RuntimeException.class,
            () -> service.payOrder(orderId, userId, PaymentMethod.CARD, " "));
        verifyNoInteractions(orderService, paymentGateway, repository);
    }

    @Test
    void payOrder_invalidCardNumber_throwsWithoutSavingPayment() {
        for (String invalid : List.of("string", "1234", "4111-1111-abcd-1111", "41111111111111111111")) {
            RuntimeException ex = assertThrows(RuntimeException.class,
                () -> service.payOrder(orderId, userId, PaymentMethod.CARD, invalid));
            assertEquals("Invalid card number: it must contain between 13 and 19 digits", ex.getMessage());
        }
        verifyNoInteractions(orderService, paymentGateway, repository);
    }

    @Test
    void payOrder_cardWithSpacesAndHyphens_isAccepted() {
        when(orderService.lockOrderForUser(orderId, userId)).thenReturn(buildOrder(OrderStatus.PENDING));
        when(repository.findSuccessfulPaymentByOrderId(orderId)).thenReturn(Optional.empty());
        when(paymentGateway.charge(any(), anyString(), any(), any()))
            .thenReturn(new PaymentResult(PaymentStatus.SUCCESS, "ok"));

        Payment payment = service.payOrder(orderId, userId, PaymentMethod.CARD, "4111 1111-1111 1111");

        assertEquals(PaymentStatus.SUCCESS, payment.getStatus());
    }

    @Test
    void payOrder_orderOfAnotherUser_throws() {
        when(orderService.lockOrderForUser(orderId, userId)).thenThrow(new RuntimeException("Order not found"));

        assertThrows(RuntimeException.class,
            () -> service.payOrder(orderId, userId, PaymentMethod.PAYPAL, null));
        verifyNoInteractions(paymentGateway);
    }

    @Test
    void findPaymentsByUserId_unsorted_defaultsToCreatedAtDesc() {
        Page<Payment> page = new PageImpl<>(List.of(new Payment()));
        when(repository.findPaymentsByUserId(eq(userId), any(Pageable.class))).thenReturn(page);

        assertEquals(page, service.findPaymentsByUserId(userId, PageRequest.of(0, 20)));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findPaymentsByUserId(eq(userId), captor.capture());
        assertEquals(Sort.by(Sort.Direction.DESC, "createdAt"), captor.getValue().getSort());
    }

    @Test
    void findAllPayments_invalidSortField_fallsBackToCreatedAt() {
        Page<Payment> page = new PageImpl<>(List.of(new Payment()));
        when(repository.findAllPayments(any(Pageable.class))).thenReturn(page);

        assertEquals(page, service.findAllPayments(PageRequest.of(1, 10, Sort.by(Sort.Direction.ASC, "hacked"))));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findAllPayments(captor.capture());
        assertEquals(1, captor.getValue().getPageNumber());
        assertEquals(10, captor.getValue().getPageSize());
        assertEquals(Sort.by(Sort.Direction.ASC, "createdAt"), captor.getValue().getSort());
    }

    @Test
    void findAllPayments_validSortField_isKept() {
        when(repository.findAllPayments(any(Pageable.class))).thenReturn(Page.empty());

        service.findAllPayments(PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "amount")));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findAllPayments(captor.capture());
        assertEquals(Sort.by(Sort.Direction.DESC, "amount"), captor.getValue().getSort());
    }

    @Test
    void refundOrder_success_marksPaymentRefunded() {
        Payment paid = new Payment(UUID.randomUUID(), orderId, PaymentMethod.CARD,
            PaymentStatus.SUCCESS, total, "EUR", Instant.now());
        when(repository.findSuccessfulPaymentByOrderId(orderId)).thenReturn(Optional.of(paid));
        when(paymentGateway.refund(total, "EUR")).thenReturn(new PaymentResult(PaymentStatus.REFUNDED, "ok"));

        Payment refunded = service.refundOrder(orderId);

        assertEquals(PaymentStatus.REFUNDED, refunded.getStatus());
        InOrder inOrder = inOrder(orderService, paymentGateway, repository);
        inOrder.verify(orderService).cancelPaidOrder(orderId);
        inOrder.verify(paymentGateway).refund(total, "EUR");
        inOrder.verify(repository).updateStatus(paid.getId(), PaymentStatus.REFUNDED);
    }

    @Test
    void refundOrder_withoutSuccessfulPayment_throws() {
        when(repository.findSuccessfulPaymentByOrderId(orderId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.refundOrder(orderId));
        verifyNoInteractions(paymentGateway);
    }

    @Test
    void refundOrder_orderNotPaid_doesNotRefund() {
        doThrow(new BusinessRuleViolationException("Only paid orders can be refunded, current status is PENDING"))
            .when(orderService).cancelPaidOrder(orderId);

        assertThrows(BusinessRuleViolationException.class, () -> service.refundOrder(orderId));
        verifyNoInteractions(paymentGateway);
        verify(repository, never()).updateStatus(any(), any());
    }

    @Test
    void refundOrder_gatewayFails_throwsAndPaymentNotUpdated() {
        Payment paid = new Payment(UUID.randomUUID(), orderId, PaymentMethod.CARD,
            PaymentStatus.SUCCESS, total, "EUR", Instant.now());
        when(repository.findSuccessfulPaymentByOrderId(orderId)).thenReturn(Optional.of(paid));
        when(paymentGateway.refund(total, "EUR")).thenReturn(new PaymentResult(PaymentStatus.FAILED, "Invalid amount"));

        assertThrows(BusinessRuleViolationException.class, () -> service.refundOrder(orderId));
        verify(repository, never()).updateStatus(any(), any());
    }
}
