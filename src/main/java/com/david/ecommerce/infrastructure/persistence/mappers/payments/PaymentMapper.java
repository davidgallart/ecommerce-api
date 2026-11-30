package com.david.ecommerce.infrastructure.persistence.mappers.payments;

import com.david.ecommerce.domain.model.money.Money;
import com.david.ecommerce.domain.model.payments.Payment;
import com.david.ecommerce.infrastructure.controller.payments.response.PaymentResponse;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.payments.PaymentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", imports = Money.class)
public interface PaymentMapper {

    @Mapping(source = "order.id", target = "orderId")
    Payment toDomain(PaymentEntity entity);

    @Mapping(target = "amount", expression = "java(Money.toMajorUnits(payment.getAmount(), payment.getCurrency()))")
    PaymentResponse toResponse(Payment payment);
}
