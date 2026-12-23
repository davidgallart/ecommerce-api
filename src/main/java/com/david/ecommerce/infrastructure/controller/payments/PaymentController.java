package com.david.ecommerce.infrastructure.controller.payments;

import com.david.ecommerce.domain.model.payments.Payment;
import com.david.ecommerce.domain.ports.in.payments.PaymentUseCase;
import com.david.ecommerce.infrastructure.controller.PageRequests;
import com.david.ecommerce.infrastructure.controller.payments.request.PaymentRequest;
import com.david.ecommerce.infrastructure.controller.payments.response.PaymentResponse;
import com.david.ecommerce.infrastructure.controller.response.PageResponse;
import com.david.ecommerce.infrastructure.persistence.mappers.payments.PaymentMapper;
import com.david.ecommerce.infrastructure.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

@Tag(name = "Payments")
@ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
@RestController
@RequiredArgsConstructor
public class PaymentController {
    private static final String PAGE = "Page number, starting at 0";
    private static final String SIZE = "Page size, between 1 and 100";
    private static final String SORT = "Sort field: createdAt, amount, status or method";
    private static final String DIRECTION = "Sort direction: asc or desc";

    private final PaymentUseCase service;
    private final PaymentMapper mapper;

    @Operation(summary = "Pay one of my orders",
        description = "Simulated payment gateway. Methods: CARD, PAYPAL or CASH_ON_DELIVERY. "
            + "CARD needs a card number of 13 to 19 digits; any card ending in 0000 is declined. "
            + "A declined payment is returned with status FAILED and the order stays PENDING, so it can be retried. "
            + "Limited to 5 requests per minute.")
    @ApiResponse(responseCode = "200", description = "Payment SUCCESS (order becomes PAID) or FAILED")
    @ApiResponse(responseCode = "400", description = "Missing method or invalid card number")
    @ApiResponse(responseCode = "404", description = "Order not found or not mine")
    @ApiResponse(responseCode = "409", description = "Order already paid")
    @ApiResponse(responseCode = "422", description = "Order is not PENDING")
    @ApiResponse(responseCode = "429", description = "Too many payment requests")
    @PostMapping("/orders/{orderId}/payments")
    public ResponseEntity<PaymentResponse> payOrder(@AuthenticationPrincipal AuthenticatedUser user,
                                                    @PathVariable UUID orderId,
                                                    @Valid @RequestBody PaymentRequest request) {
        Payment payment = service.payOrder(orderId, user.id(), request.method(), request.cardNumber());
        return ResponseEntity.ok(mapper.toResponse(payment));
    }

    @Operation(summary = "Refund an order (admin)",
        description = "Cancels a PAID order, returns the stock and marks its payment as REFUNDED, all at once. "
            + "Limited to 5 requests per minute.")
    @ApiResponse(responseCode = "200", description = "Refunded payment")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @ApiResponse(responseCode = "404", description = "Order or successful payment not found")
    @ApiResponse(responseCode = "409", description = "The status was changed by another request at the same time")
    @ApiResponse(responseCode = "422", description = "Order is not PAID or the refund failed")
    @ApiResponse(responseCode = "429", description = "Too many payment requests")
    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/orders/{orderId}/refund")
    public ResponseEntity<PaymentResponse> refundOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(mapper.toResponse(service.refundOrder(orderId)));
    }

    @Operation(summary = "List my payments", description = "Includes failed and refunded payments.")
    @ApiResponse(responseCode = "200", description = "Page of payments of the logged-in user")
    @ApiResponse(responseCode = "400", description = "Invalid sort field")
    @ApiResponse(responseCode = "429", description = "Too many requests")
    @GetMapping("/payments")
    public ResponseEntity<PageResponse<PaymentResponse>> findMyPayments(
        @AuthenticationPrincipal AuthenticatedUser user,
        @Parameter(description = PAGE) @RequestParam(defaultValue = "0") int page,
        @Parameter(description = SIZE) @RequestParam(defaultValue = "20") int size,
        @Parameter(description = SORT) @RequestParam(defaultValue = "createdAt") String sort,
        @Parameter(description = DIRECTION) @RequestParam(defaultValue = "desc") String direction) {

        Page<PaymentResponse> result = service.findPaymentsByUserId(user.id(),
                PageRequests.of(page, size, sort, direction))
            .map(mapper::toResponse);
        return ResponseEntity.ok(PageResponse.from(result));
    }

    @Operation(summary = "List all payments (admin)")
    @ApiResponse(responseCode = "200", description = "Page of payments")
    @ApiResponse(responseCode = "400", description = "Invalid sort field")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @ApiResponse(responseCode = "429", description = "Too many requests")
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/payments/all")
    public ResponseEntity<PageResponse<PaymentResponse>> findAllPayments(
        @Parameter(description = PAGE) @RequestParam(defaultValue = "0") int page,
        @Parameter(description = SIZE) @RequestParam(defaultValue = "20") int size,
        @Parameter(description = SORT) @RequestParam(defaultValue = "createdAt") String sort,
        @Parameter(description = DIRECTION) @RequestParam(defaultValue = "desc") String direction) {

        Page<PaymentResponse> result = service.findAllPayments(PageRequests.of(page, size, sort, direction))
            .map(mapper::toResponse);
        return ResponseEntity.ok(PageResponse.from(result));
    }
}
