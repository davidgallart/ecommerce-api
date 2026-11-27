package com.david.ecommerce.infrastructure.payments;

import com.david.ecommerce.domain.model.payments.PaymentMethod;
import com.david.ecommerce.domain.model.payments.PaymentStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentGatewayImplTest {

    private final PaymentGatewayImpl gateway = new PaymentGatewayImpl();
    private final BigDecimal amount = new BigDecimal("10.00");

    @Test
    void charge_validCard_success() {
        assertEquals(PaymentStatus.SUCCESS,
            gateway.charge(amount, "EUR", PaymentMethod.CARD, "4111 1111 1111 1111").status());
    }

    @Test
    void charge_cardEndingIn0000_declined() {
        assertEquals(PaymentStatus.FAILED,
            gateway.charge(amount, "EUR", PaymentMethod.CARD, "4111111111110000").status());
    }

    @Test
    void charge_paypalAndCashOnDelivery_success() {
        assertEquals(PaymentStatus.SUCCESS, gateway.charge(amount, "EUR", PaymentMethod.PAYPAL, null).status());
        assertEquals(PaymentStatus.SUCCESS, gateway.charge(amount, "EUR", PaymentMethod.CASH_ON_DELIVERY, null).status());
    }

    @Test
    void charge_zeroAmount_failed() {
        assertEquals(PaymentStatus.FAILED, gateway.charge(BigDecimal.ZERO, "EUR", PaymentMethod.PAYPAL, null).status());
    }

    @Test
    void refund_validAmount_refunded() {
        assertEquals(PaymentStatus.REFUNDED, gateway.refund(amount, "EUR").status());
    }
}
