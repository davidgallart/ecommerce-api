package com.david.ecommerce.application.service.address;

import com.david.ecommerce.application.service.PageableSanitizer;
import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.address.Address;
import com.david.ecommerce.domain.ports.in.address.AddressUseCase;
import com.david.ecommerce.domain.ports.out.address.AddressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AddressService implements AddressUseCase {
    private static final String ADDRESS_NOT_FOUND = "Address not found";
    private static final Set<String> SORT_FIELDS = Set.of("fullName", "city", "country", "postalCode");

    private final AddressRepository repository;

    @Override
    public Page<Address> findAll(Pageable pageable) {
        return repository.findAll(
            PageableSanitizer.sanitize(pageable, SORT_FIELDS, "fullName", Sort.Direction.ASC));
    }

    @Override
    public List<Address> findAddressByUserId(UUID userId) {
        return repository.findAddressByUserId(userId);
    }

    @Override
    public Address findAddressForUser(UUID addressId, UUID userId) {
        return repository.findAddressByIdAndUserId(addressId, userId)
            .orElseThrow(() -> new NotFoundException(ADDRESS_NOT_FOUND));
    }

    @Override
    @Transactional
    public Address save(UUID userId, Address address) {
        address.setUserId(userId);
        address.setId(UUID.randomUUID());
        repository.save(address);
        return address;
    }

    @Override
    @Transactional
    public void update(UUID addressId, UUID userId, Address address) {
        if (repository.update(addressId, userId, address) == 0) {
            throw new NotFoundException(ADDRESS_NOT_FOUND);
        }
    }

    @Override
    @Transactional
    public void delete(UUID addressId, UUID userId) {
        if (repository.deleteAddress(addressId, userId) == 0) {
            throw new NotFoundException(ADDRESS_NOT_FOUND);
        }
    }
}
