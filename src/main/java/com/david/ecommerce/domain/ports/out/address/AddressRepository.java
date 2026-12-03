package com.david.ecommerce.domain.ports.out.address;

import com.david.ecommerce.domain.model.address.Address;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AddressRepository {

    Page<Address> findAll(Pageable pageable);

    List<Address> findAddressByUserId(UUID userId);

    Optional<Address> findAddressByIdAndUserId(UUID addressId, UUID userId);

    void save(Address address);

    int update(UUID addressId, UUID userId, Address address);

    int deleteAddress(UUID addressId, UUID userId);

}
