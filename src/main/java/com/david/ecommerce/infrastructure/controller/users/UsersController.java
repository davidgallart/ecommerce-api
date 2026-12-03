package com.david.ecommerce.infrastructure.controller.users;

import com.david.ecommerce.domain.ports.in.users.UsersUseCase;
import com.david.ecommerce.infrastructure.controller.PageRequests;
import com.david.ecommerce.infrastructure.controller.response.PageResponse;
import com.david.ecommerce.infrastructure.controller.users.request.AdminUpdateUserRequest;
import com.david.ecommerce.infrastructure.controller.users.request.UpdateProfileRequest;
import com.david.ecommerce.infrastructure.controller.users.response.UsersResponse;
import com.david.ecommerce.infrastructure.persistence.mappers.users.UsersMapper;
import com.david.ecommerce.infrastructure.security.AuthenticatedUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UsersController {
    private final UsersUseCase service;
    private final UsersMapper mapper;

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<PageResponse<UsersResponse>> listAllUsers(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "createdAt") String sort,
        @RequestParam(defaultValue = "desc") String direction) {
        Pageable pageable = PageRequests.of(page, size, sort, direction);
        return ResponseEntity.ok(PageResponse.from(service.findAllUsers(pageable).map(mapper::toResponse)));
    }

    @GetMapping("/me")
    public ResponseEntity<UsersResponse> findMe(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(mapper.toResponse(service.findUserById(user.id())));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<UsersResponse> findUserById(@PathVariable UUID id) {
        return ResponseEntity.ok(mapper.toResponse(service.findUserById(id)));
    }

    @PutMapping("/me")
    public ResponseEntity<UsersResponse> updateMe(@AuthenticationPrincipal AuthenticatedUser user,
                                                  @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(mapper.toResponse(
            service.updateProfile(user.id(), mapper.toDomain(request))));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<UsersResponse> updateUser(@AuthenticationPrincipal AuthenticatedUser admin,
                                                    @PathVariable UUID id,
                                                    @Valid @RequestBody AdminUpdateUserRequest request) {
        return ResponseEntity.ok(mapper.toResponse(
            service.updateUser(id, mapper.toDomain(request), admin.id())));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        service.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
