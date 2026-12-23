package com.david.ecommerce.infrastructure.controller.users;

import com.david.ecommerce.domain.ports.in.users.UsersUseCase;
import com.david.ecommerce.infrastructure.controller.PageRequests;
import com.david.ecommerce.infrastructure.controller.response.PageResponse;
import com.david.ecommerce.infrastructure.controller.users.request.AdminUpdateUserRequest;
import com.david.ecommerce.infrastructure.controller.users.request.UpdateProfileRequest;
import com.david.ecommerce.infrastructure.controller.users.response.UsersResponse;
import com.david.ecommerce.infrastructure.persistence.mappers.users.UsersMapper;
import com.david.ecommerce.infrastructure.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@Tag(name = "Users")
@ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
@ApiResponse(responseCode = "429", description = "Too many requests")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UsersController {
    private final UsersUseCase service;
    private final UsersMapper mapper;

    @Operation(summary = "List users (admin)", description = "Paginated list of all users, including deactivated ones.")
    @ApiResponse(responseCode = "200", description = "Page of users")
    @ApiResponse(responseCode = "400", description = "Invalid sort field")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<PageResponse<UsersResponse>> listAllUsers(
        @Parameter(description = "Page number, starting at 0") @RequestParam(defaultValue = "0") int page,
        @Parameter(description = "Page size, between 1 and 100") @RequestParam(defaultValue = "20") int size,
        @Parameter(description = "Sort field: email, firstName, lastName or createdAt") @RequestParam(defaultValue = "createdAt") String sort,
        @Parameter(description = "Sort direction: asc or desc") @RequestParam(defaultValue = "desc") String direction) {
        Pageable pageable = PageRequests.of(page, size, sort, direction);
        return ResponseEntity.ok(PageResponse.from(service.findAllUsers(pageable).map(mapper::toResponse)));
    }

    @Operation(summary = "Get my profile")
    @ApiResponse(responseCode = "200", description = "Profile of the logged-in user")
    @GetMapping("/me")
    public ResponseEntity<UsersResponse> findMe(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(mapper.toResponse(service.findUserById(user.id())));
    }

    @Operation(summary = "Get a user (admin)")
    @ApiResponse(responseCode = "200", description = "User found")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @ApiResponse(responseCode = "404", description = "User not found")
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<UsersResponse> findUserById(@PathVariable UUID id) {
        return ResponseEntity.ok(mapper.toResponse(service.findUserById(id)));
    }

    @Operation(summary = "Update my profile",
        description = "Partial update: only the fields sent are changed. At least one field is required.")
    @ApiResponse(responseCode = "200", description = "Updated profile")
    @ApiResponse(responseCode = "400", description = "No fields sent or invalid values")
    @ApiResponse(responseCode = "409", description = "Email already in use")
    @PutMapping("/me")
    public ResponseEntity<UsersResponse> updateMe(@AuthenticationPrincipal AuthenticatedUser user,
                                                  @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(mapper.toResponse(
            service.updateProfile(user.id(), mapper.toDomain(request))));
    }

    @Operation(summary = "Update a user (admin)",
        description = "Partial update of email, name and role. An admin cannot remove their own admin role.")
    @ApiResponse(responseCode = "200", description = "Updated user")
    @ApiResponse(responseCode = "400", description = "No fields sent or invalid values")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @ApiResponse(responseCode = "404", description = "User not found")
    @ApiResponse(responseCode = "409", description = "Email already in use")
    @ApiResponse(responseCode = "422", description = "An admin cannot remove their own admin role")
    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<UsersResponse> updateUser(@AuthenticationPrincipal AuthenticatedUser admin,
                                                    @PathVariable UUID id,
                                                    @Valid @RequestBody AdminUpdateUserRequest request) {
        return ResponseEntity.ok(mapper.toResponse(
            service.updateUser(id, mapper.toDomain(request), admin.id())));
    }

    @Operation(summary = "Deactivate a user (admin)",
        description = "The user is not deleted: they can no longer log in, their tokens stop working, "
            + "and their orders, cart and addresses are kept.")
    @ApiResponse(responseCode = "204", description = "User deactivated")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @ApiResponse(responseCode = "404", description = "User not found")
    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        service.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
