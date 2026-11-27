package com.david.ecommerce.application.service.address;

import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.address.Address;
import com.david.ecommerce.domain.ports.in.address.AddressUseCase;
import com.david.ecommerce.domain.ports.out.address.AddressRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AddressService implements AddressUseCase {

    private final AddressRepository repository;

    @Override
    public List<Address> findAll() {
        return repository.findAll();
    }

    @Override
    public List<Address> findAddressByUserId(UUID userId) {

        List<Address> addresses = repository.findAddressByUserId(userId);

        if (addresses.isEmpty()) {
            throw new NotFoundException("Address not found for this user");

        }
        return addresses;
    }

    @Override
    public Address save(UUID userId, Address address) {
        address.setUserId(userId);
        address.setId(UUID.randomUUID());
        int created = repository.save(address);
        if (created > 0) {
            return address;
        } else {
            return null;
        }
    }

    @Override
    public void update(UUID addressId, UUID userId, Address address) {
        int updatedRows = repository.update(addressId, userId, address);

        if (updatedRows == 0) {
            throw new NotFoundException("Address not found");
        }

    }


    @Override
    @Transactional
    public void delete(UUID addressId, UUID userId) {
        int deletedRows = repository.deleteAddress(addressId, userId);

        if (deletedRows == 0) {
            throw new NotFoundException("Address not found");
        }
    }
}
