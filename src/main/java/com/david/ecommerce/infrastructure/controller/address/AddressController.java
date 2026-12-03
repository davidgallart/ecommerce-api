package com.david.ecommerce.infrastructure.controller.address;

import com.david.ecommerce.domain.model.address.Address;
import com.david.ecommerce.domain.ports.in.address.AddressUseCase;
import com.david.ecommerce.infrastructure.controller.PageRequests;
import com.david.ecommerce.infrastructure.controller.address.request.AddressRequest;
import com.david.ecommerce.infrastructure.controller.address.response.AddressResponse;
import com.david.ecommerce.infrastructure.controller.response.PageResponse;
import com.david.ecommerce.infrastructure.persistence.mappers.address.AddressMapper;
import com.david.ecommerce.infrastructure.security.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/address")
@RequiredArgsConstructor
public class AddressController {
    private final AddressUseCase service;
    private final AddressMapper mapper;

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<PageResponse<AddressResponse>> findAllAddress(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "fullName") String sort,
        @RequestParam(defaultValue = "asc") String direction) {
        Pageable pageable = PageRequests.of(page, size, sort, direction);
        return ResponseEntity.ok(PageResponse.from(service.findAll(pageable).map(mapper::toResponse)));
    }

    @GetMapping
    public ResponseEntity<List<AddressResponse>> findAddress(@AuthenticationPrincipal AuthenticatedUser user) {

        return ResponseEntity.ok(mapper.toResponse(service.findAddressByUserId(user.id())));
    }

    @PostMapping
    public ResponseEntity<AddressResponse> saveAddress(
        @AuthenticationPrincipal AuthenticatedUser user,
        @Valid @RequestBody AddressRequest request) {
        Address address = service.save(user.id(), mapper.toDomain(request));

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(mapper.toResponse(address));
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<Void> updateAddress(
        @AuthenticationPrincipal AuthenticatedUser user,
        @PathVariable UUID addressId,
        @Valid @RequestBody AddressRequest request
    ) {
        service.update(addressId, user.id(), mapper.toDomain(request));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
        @AuthenticationPrincipal AuthenticatedUser user,
        @PathVariable UUID addressId) {
        service.delete(addressId, user.id());
        return ResponseEntity.noContent().build();

    }
}
