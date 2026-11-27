package com.david.ecommerce.domain.ports.out.payments;

import com.david.ecommerce.domain.model.payments.PaymentMethod;
import com.david.ecommerce.domain.model.payments.PaymentResult;

import java.math.BigDecimal;

public interface PaymentGateway {

    PaymentResult charge(BigDecimal amount, String currency, PaymentMethod method, String cardNumber);

    PaymentResult refund(BigDecimal amount, String currency);
}
