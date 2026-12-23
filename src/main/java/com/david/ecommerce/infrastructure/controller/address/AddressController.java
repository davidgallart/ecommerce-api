package com.david.ecommerce.infrastructure.controller.address;

import com.david.ecommerce.domain.model.address.Address;
import com.david.ecommerce.domain.ports.in.address.AddressUseCase;
import com.david.ecommerce.infrastructure.controller.PageRequests;
import com.david.ecommerce.infrastructure.controller.address.request.AddressRequest;
import com.david.ecommerce.infrastructure.controller.address.response.AddressResponse;
import com.david.ecommerce.infrastructure.controller.response.PageResponse;
import com.david.ecommerce.infrastructure.persistence.mappers.address.AddressMapper;
import com.david.ecommerce.infrastructure.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@Tag(name = "Addresses")
@ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
@ApiResponse(responseCode = "429", description = "Too many requests")
@RestController
@RequestMapping("/address")
@RequiredArgsConstructor
public class AddressController {
    private final AddressUseCase service;
    private final AddressMapper mapper;

    @Operation(summary = "List addresses (admin)", description = "Paginated list of the addresses of all users.")
    @ApiResponse(responseCode = "200", description = "Page of addresses")
    @ApiResponse(responseCode = "400", description = "Invalid sort field")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<PageResponse<AddressResponse>> findAllAddress(
        @Parameter(description = "Page number, starting at 0") @RequestParam(defaultValue = "0") int page,
        @Parameter(description = "Page size, between 1 and 100") @RequestParam(defaultValue = "20") int size,
        @Parameter(description = "Sort field: fullName, city, country or postalCode") @RequestParam(defaultValue = "fullName") String sort,
        @Parameter(description = "Sort direction: asc or desc") @RequestParam(defaultValue = "asc") String direction) {
        Pageable pageable = PageRequests.of(page, size, sort, direction);
        return ResponseEntity.ok(PageResponse.from(service.findAll(pageable).map(mapper::toResponse)));
    }

    @Operation(summary = "List my addresses", description = "Empty list if the user has no addresses.")
    @ApiResponse(responseCode = "200", description = "Addresses of the logged-in user")
    @GetMapping
    public ResponseEntity<List<AddressResponse>> findAddress(@AuthenticationPrincipal AuthenticatedUser user) {

        return ResponseEntity.ok(mapper.toResponse(service.findAddressByUserId(user.id())));
    }

    @Operation(summary = "Add an address", description = "Needed before checkout: the order is shipped to one of my addresses.")
    @ApiResponse(responseCode = "201", description = "Address created")
    @ApiResponse(responseCode = "400", description = "Invalid values")
    @PostMapping
    public ResponseEntity<AddressResponse> saveAddress(
        @AuthenticationPrincipal AuthenticatedUser user,
        @Valid @RequestBody AddressRequest request) {
        Address address = service.save(user.id(), mapper.toDomain(request));

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(mapper.toResponse(address));
    }

    @Operation(summary = "Update one of my addresses",
        description = "Existing orders are not affected: they keep a copy of the address used.")
    @ApiResponse(responseCode = "204", description = "Address updated")
    @ApiResponse(responseCode = "400", description = "Invalid values")
    @ApiResponse(responseCode = "404", description = "Address not found or not mine")
    @PutMapping("/{addressId}")
    public ResponseEntity<Void> updateAddress(
        @AuthenticationPrincipal AuthenticatedUser user,
        @PathVariable UUID addressId,
        @Valid @RequestBody AddressRequest request
    ) {
        service.update(addressId, user.id(), mapper.toDomain(request));
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Delete one of my addresses",
        description = "Existing orders are not affected: they keep a copy of the address used.")
    @ApiResponse(responseCode = "204", description = "Address deleted")
    @ApiResponse(responseCode = "404", description = "Address not found or not mine")
    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
        @AuthenticationPrincipal AuthenticatedUser user,
        @PathVariable UUID addressId) {
        service.delete(addressId, user.id());
        return ResponseEntity.noContent().build();

    }
}
