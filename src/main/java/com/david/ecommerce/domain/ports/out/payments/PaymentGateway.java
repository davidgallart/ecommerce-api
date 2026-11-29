package com.david.ecommerce.domain.ports.out.payments;

import com.david.ecommerce.domain.model.payments.PaymentMethod;
import com.david.ecommerce.domain.model.payments.PaymentResult;

public interface PaymentGateway {

    PaymentResult charge(Long amount, String currency, PaymentMethod method, String cardNumber);

    PaymentResult refund(Long amount, String currency);
}
