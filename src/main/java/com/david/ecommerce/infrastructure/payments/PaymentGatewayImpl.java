package com.david.ecommerce.infrastructure.payments;

import com.david.ecommerce.domain.model.payments.PaymentMethod;
import com.david.ecommerce.domain.model.payments.PaymentResult;
import com.david.ecommerce.domain.model.payments.PaymentStatus;
import com.david.ecommerce.domain.ports.out.payments.PaymentGateway;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PaymentGatewayImpl implements PaymentGateway {

    static final String DECLINED_CARD_SUFFIX = "0000";

    @Override
    public PaymentResult charge(BigDecimal amount, String currency, PaymentMethod method, String cardNumber) {
        if (amount == null || amount.signum() <= 0) {
            return new PaymentResult(PaymentStatus.FAILED, "Invalid amount");
        }
        if (method == PaymentMethod.CARD && cardNumber != null
            && cardNumber.replaceAll("[\\s-]", "").endsWith(DECLINED_CARD_SUFFIX)) {
            return new PaymentResult(PaymentStatus.FAILED, "Card declined");
        }
        return new PaymentResult(PaymentStatus.SUCCESS, "Payment approved");
    }

    @Override
    public PaymentResult refund(BigDecimal amount, String currency) {
        if (amount == null || amount.signum() <= 0) {
            return new PaymentResult(PaymentStatus.FAILED, "Invalid amount");
        }
        return new PaymentResult(PaymentStatus.REFUNDED, "Refund approved");
    }
}
