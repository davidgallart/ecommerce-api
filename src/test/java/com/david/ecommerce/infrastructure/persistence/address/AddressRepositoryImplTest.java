package com.david.ecommerce.infrastructure.persistence.address;

import com.david.ecommerce.domain.model.address.Address;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.address.AddressEntity;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.address.AddressJpaRepository;
import com.david.ecommerce.infrastructure.persistence.mappers.address.AddressMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AddressRepositoryImplTest {

    @Mock
    private AddressJpaRepository jpaRepository;

    @Mock
    private AddressMapper mapper;

    @InjectMocks
    private AddressRepositoryImpl repository;

    @Test
    void findAll_ok() {
        List<AddressEntity> entities = List.of(new AddressEntity());
        List<Address> addresses = List.of(new Address());

        when(jpaRepository.findAll()).thenReturn(entities);
        when(mapper.toDomain(entities)).thenReturn(addresses);

        List<Address> result = repository.findAll();

        assertEquals(addresses, result);

        verify(jpaRepository).findAll();
        verify(mapper).toDomain(entities);
    }

    @Test
    void findAddressByUserId_ok() {
        UUID userId = UUID.randomUUID();

        List<AddressEntity> entities = List.of(new AddressEntity());
        List<Address> addresses = List.of(new Address());

        when(jpaRepository.findByUserId(userId)).thenReturn(entities);
        when(mapper.toDomain(entities)).thenReturn(addresses);

        List<Address> result = repository.findAddressByUserId(userId);

        assertEquals(addresses, result);

        verify(jpaRepository).findByUserId(userId);
        verify(mapper).toDomain(entities);
    }

    @Test
    void findAddressByIdAndUserId_ok() {
        UUID addressId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        AddressEntity entity = new AddressEntity();
        Address address = new Address();

        when(jpaRepository.findByIdAndUserId(addressId, userId))
            .thenReturn(Optional.of(entity));

        when(mapper.toDomain(entity)).thenReturn(address);

        Optional<Address> result =
            repository.findAddressByIdAndUserId(addressId, userId);

        assertTrue(result.isPresent());
        assertEquals(address, result.get());

        verify(jpaRepository).findByIdAndUserId(addressId, userId);
        verify(mapper).toDomain(entity);
    }

    @Test
    void findAddressByIdAndUserId_empty() {
        UUID addressId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(jpaRepository.findByIdAndUserId(addressId, userId))
            .thenReturn(Optional.empty());

        Optional<Address> result =
            repository.findAddressByIdAndUserId(addressId, userId);

        assertTrue(result.isEmpty());

        verify(jpaRepository).findByIdAndUserId(addressId, userId);
    }

    @Test
    void save_ok() {
        Address address = new Address(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "Nombre",
            "Calle",
            "Ciudad",
            "12345",
            "Pais",
            "600000000",
            true
        );

        when(jpaRepository.createAddress(
            address.getId(),
            address.getUserId(),
            address.getFullName(),
            address.getStreet(),
            address.getCity(),
            address.getPostalCode(),
            address.getCountry(),
            address.getPhone(),
            address.getIsDefault()
        )).thenReturn(1);

        int result = repository.save(address);

        assertEquals(1, result);

        verify(jpaRepository).createAddress(
            address.getId(),
            address.getUserId(),
            address.getFullName(),
            address.getStreet(),
            address.getCity(),
            address.getPostalCode(),
            address.getCountry(),
            address.getPhone(),
            address.getIsDefault()
        );
    }

    @Test
    void update_ok() {
        UUID addressId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Address address = new Address(
            addressId,
            userId,
            "Nombre",
            "Calle",
            "Ciudad",
            "12345",
            "Pais",
            "600000000",
            true
        );

        when(jpaRepository.updateAddress(
            addressId,
            userId,
            address.getFullName(),
            address.getStreet(),
            address.getCity(),
            address.getPostalCode(),
            address.getCountry(),
            address.getPhone(),
            address.getIsDefault()
        )).thenReturn(1);

        int result = repository.update(addressId, userId, address);

        assertEquals(1, result);

        verify(jpaRepository).updateAddress(
            addressId,
            userId,
            address.getFullName(),
            address.getStreet(),
            address.getCity(),
            address.getPostalCode(),
            address.getCountry(),
            address.getPhone(),
            address.getIsDefault()
        );
    }

    @Test
    void deleteAddress_ok() {
        UUID addressId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(jpaRepository.deleteAddress(addressId, userId)).thenReturn(1);

        int result = repository.deleteAddress(addressId, userId);

        assertEquals(1, result);

        verify(jpaRepository).deleteAddress(addressId, userId);
    }
}
