package com.david.ecommerce.infrastructure.persistence.mappers.order;

import com.david.ecommerce.domain.model.address.Address;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class ShippingAddressJsonMapper {

    private final ObjectMapper objectMapper;

    public String toJson(Address address) {
        try {
            return objectMapper.writeValueAsString(address);
        } catch (JacksonException e) {
            throw new IllegalStateException("Error serializing shipping address", e);
        }
    }

    public Address fromJson(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(json, Address.class);
        } catch (JacksonException e) {
            throw new IllegalStateException("Error deserializing shipping address", e);
        }
    }
}
