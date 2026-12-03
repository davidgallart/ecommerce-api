package com.david.ecommerce.domain.ports.in.address;

import com.david.ecommerce.domain.model.address.Address;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface AddressUseCase {
    Page<Address> findAll(Pageable pageable);

    List<Address> findAddressByUserId(UUID userId);
    Address findAddressForUser(UUID addressId, UUID userId);

    Address save(UUID userId, Address address);

    void update(UUID addressId, UUID userId, Address address);

    void delete(UUID addressId, UUID userId);
}
