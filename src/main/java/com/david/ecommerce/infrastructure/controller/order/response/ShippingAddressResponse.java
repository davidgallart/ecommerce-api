package com.david.ecommerce.infrastructure.controller.order.response;

public record ShippingAddressResponse(
    String fullName,
    String street,
    String city,
    String postalCode,
    String country,
    String phone
) {
}