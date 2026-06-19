package com.david.ecommerce.infrastructure.controller.address.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class AddressRequest {
    @NotBlank
    private String fullName;
    @NotBlank
    private String street;
    @NotBlank
    private String city;
    @NotBlank
    @Size(max = 5)
    private String postalCode;
    @NotBlank
    private String country;
    @NotBlank
    @Size(max = 20)
    private String phone;
    private Boolean isDefault;
}
