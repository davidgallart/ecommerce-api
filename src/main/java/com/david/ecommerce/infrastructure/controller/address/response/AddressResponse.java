package com.david.ecommerce.infrastructure.controller.address.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@AllArgsConstructor
@Getter
public class AddressResponse {
    private UUID id;
    private String fullName;
    private String street;
    private String city;
    private String postalCode;
    private String country;
    private String phone;
    private Boolean isDefault;
}
