package com.david.ecommerce.domain.ports.out.address;

import com.david.ecommerce.domain.model.address.Address;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AddressRepository {

    List<Address> findAll();

    List<Address> findAddressByUserId(UUID userId);

    Optional<Address> findAddressByIdAndUserId(UUID addressId, UUID userId);

    void save(Address address);

    int update(UUID addressId, UUID userId, Address address);

    int deleteAddress(UUID addressId, UUID userId);

}
