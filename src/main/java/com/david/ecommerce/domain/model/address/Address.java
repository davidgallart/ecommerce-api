package com.david.ecommerce.domain.model.address;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Address {
    private UUID id;
    private UUID userId;
    private String fullName;
    private String street;
    private String city;
    private String postalCode;
    private String country;
    private String phone;
    private Boolean isDefault;
}
