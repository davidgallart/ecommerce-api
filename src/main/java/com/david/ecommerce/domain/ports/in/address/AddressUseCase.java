package com.david.ecommerce.domain.ports.in.address;

import com.david.ecommerce.domain.model.address.Address;

import java.util.List;
import java.util.UUID;

public interface AddressUseCase {
    List<Address> findAll();

    List<Address> findAddressByUserId(UUID userId);
    Address findAddressForUser(UUID addressId, UUID userId);

    Address save(UUID userId, Address address);

    void update(UUID addressId, UUID userId, Address address);

    void delete(UUID addressId, UUID userId);
}
