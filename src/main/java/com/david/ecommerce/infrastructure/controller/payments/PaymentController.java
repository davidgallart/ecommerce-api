package com.david.ecommerce.infrastructure.controller.payments;

import com.david.ecommerce.domain.model.payments.Payment;
import com.david.ecommerce.domain.ports.in.payments.PaymentUseCase;
import com.david.ecommerce.infrastructure.controller.payments.request.PaymentRequest;
import com.david.ecommerce.infrastructure.controller.payments.response.PaymentResponse;
import com.david.ecommerce.infrastructure.controller.response.PageResponse;
import com.david.ecommerce.infrastructure.persistence.mappers.payments.PaymentMapper;
import com.david.ecommerce.infrastructure.persistence.security.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentUseCase service;
    private final PaymentMapper mapper;

    @PostMapping("/orders/{orderId}/payments")
    public ResponseEntity<PaymentResponse> payOrder(@AuthenticationPrincipal AuthenticatedUser user,
                                                    @PathVariable UUID orderId,
                                                    @Valid @RequestBody PaymentRequest request) {
        Payment payment = service.payOrder(orderId, user.id(), request.method(), request.cardNumber());
        return ResponseEntity.ok(mapper.toResponse(payment));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/orders/{orderId}/refund")
    public ResponseEntity<PaymentResponse> refundOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(mapper.toResponse(service.refundOrder(orderId)));
    }

    @GetMapping("/payments")
    public ResponseEntity<PageResponse<PaymentResponse>> findMyPayments(
        @AuthenticationPrincipal AuthenticatedUser user,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "createdAt") String sort,
        @RequestParam(defaultValue = "desc") String direction) {

        Page<PaymentResponse> result = service.findPaymentsByUserId(user.id(),
                buildPageable(page, size, sort, direction))
            .map(mapper::toResponse);
        return ResponseEntity.ok(PageResponse.from(result));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/payments/all")
    public ResponseEntity<PageResponse<PaymentResponse>> findAllPayments(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "createdAt") String sort,
        @RequestParam(defaultValue = "desc") String direction) {

        Page<PaymentResponse> result = service.findAllPayments(buildPageable(page, size, sort, direction))
            .map(mapper::toResponse);
        return ResponseEntity.ok(PageResponse.from(result));
    }

    private Pageable buildPageable(int page, int size, String sort, String direction) {
        Sort.Direction dir = direction.equalsIgnoreCase("desc")
            ? Sort.Direction.DESC
            : Sort.Direction.ASC;
        return PageRequest.of(page, size, Sort.by(dir, sort));
    }
}
