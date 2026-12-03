package com.david.ecommerce.infrastructure.persistence.address;

import com.david.ecommerce.domain.model.address.Address;
import com.david.ecommerce.domain.ports.out.address.AddressRepository;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.address.AddressJpaRepository;
import com.david.ecommerce.infrastructure.persistence.mappers.address.AddressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AddressRepositoryImpl implements AddressRepository {

    private final AddressJpaRepository repository;
    private final AddressMapper mapper;

    @Override
    public Page<Address> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public List<Address> findAddressByUserId(UUID userId) {
        return mapper.toDomain(repository.findByUserId(userId));
    }

    @Override
    public Optional<Address> findAddressByIdAndUserId(UUID addressId, UUID userId) {
        return repository.findByIdAndUserId(addressId, userId).map(mapper::toDomain);
    }

    @Override
    public void save(Address address) {
        repository.createAddress(address.getId(), address.getUserId(), address.getFullName(), address.getStreet(), address.getCity(), address.getPostalCode(), address.getCountry(), address.getPhone(), address.getIsDefault());
    }

    @Override
    public int update(UUID addressId, UUID userId, Address address) {
        return repository.updateAddress(addressId, userId, address.getFullName(), address.getStreet(), address.getCity(), address.getPostalCode(), address.getCountry(), address.getPhone(), address.getIsDefault());
    }

    @Override
    public int deleteAddress(UUID addressId, UUID userId) {
        return repository.deleteAddress(addressId, userId);
    }
}
