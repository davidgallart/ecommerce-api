package com.david.ecommerce.application.service.address;

import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.address.Address;
import com.david.ecommerce.domain.ports.out.address.AddressRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddressServiceTest {

    @Mock
    private AddressRepository repository;

    @InjectMocks
    private AddressService service;

    @Test
    void findAll_ok_sortsByFullNameByDefault() {
        Address address = new Address();
        Pageable sanitized = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "fullName"));
        Page<Address> page = new PageImpl<>(List.of(address), sanitized, 1);

        when(repository.findAll(sanitized)).thenReturn(page);

        Page<Address> result = service.findAll(PageRequest.of(0, 20));

        assertEquals(page, result);
    }

    @Test
    void findAddressByUserId_ok() {
        UUID userId = UUID.randomUUID();

        Address address = new Address(
            UUID.randomUUID(),
            userId,
            "Nombre",
            "Calle",
            "Ciudad",
            "12345",
            "Pais",
            "600000000",
            true
        );

        List<Address> addresses = List.of(address);

        when(repository.findAddressByUserId(userId)).thenReturn(addresses);

        List<Address> result = service.findAddressByUserId(userId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(addresses, result);
        assertEquals(userId, result.getFirst().getUserId());

        verify(repository, times(1)).findAddressByUserId(userId);
    }

    @Test
    void findAddressByUserId_withoutAddresses_returnsEmptyList() {
        UUID userId = UUID.randomUUID();

        when(repository.findAddressByUserId(userId)).thenReturn(List.of());

        List<Address> result = service.findAddressByUserId(userId);

        assertTrue(result.isEmpty());

        verify(repository, times(1)).findAddressByUserId(userId);
    }

    @Test
    void save_Address_ok() {
        UUID userId = UUID.randomUUID();

        Address address = new Address(
            null,
            null,
            "Nombre",
            "Calle",
            "Ciudad",
            "12345",
            "Pais",
            "600000000",
            true
        );

        Address result = service.save(userId, address);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals(userId, result.getUserId());
        assertEquals("Nombre", result.getFullName());
        assertEquals("Calle", result.getStreet());
        assertEquals("Ciudad", result.getCity());
        assertEquals("12345", result.getPostalCode());
        assertEquals("Pais", result.getCountry());
        assertEquals("600000000", result.getPhone());
        assertEquals(true, result.getIsDefault());

        verify(repository, times(1)).save(address);
    }

    @Test
    void findAddressForUser_ok() {
        UUID addressId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        Address address = new Address();
        address.setId(addressId);

        when(repository.findAddressByIdAndUserId(addressId, userId)).thenReturn(Optional.of(address));

        assertEquals(address, service.findAddressForUser(addressId, userId));
    }

    @Test
    void findAddressForUser_notFound_error() {
        UUID addressId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(repository.findAddressByIdAndUserId(addressId, userId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.findAddressForUser(addressId, userId));
    }

    @Test
    void update_Address_ok() {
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

        when(repository.update(addressId, userId, address)).thenReturn(1);

        assertDoesNotThrow(() -> service.update(addressId, userId, address));

        verify(repository, times(1)).update(addressId, userId, address);
    }

    @Test
    void update_Address_error() {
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

        when(repository.update(addressId, userId, address)).thenReturn(0);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.update(addressId, userId, address)
        );

        assertEquals("Address not found", exception.getMessage());

        verify(repository, times(1)).update(addressId, userId, address);
    }

    @Test
    void delete_Address_ok() {
        UUID addressId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(repository.deleteAddress(addressId, userId)).thenReturn(1);

        assertDoesNotThrow(() -> service.delete(addressId, userId));

        verify(repository, times(1)).deleteAddress(addressId, userId);
    }

    @Test
    void delete_Address_error() {
        UUID addressId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(repository.deleteAddress(addressId, userId)).thenReturn(0);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.delete(addressId, userId)
        );

        assertEquals("Address not found", exception.getMessage());

        verify(repository, times(1)).deleteAddress(addressId, userId);
    }
}
