package com.david.ecommerce.infrastructure.controller.users;

import com.david.ecommerce.domain.ports.in.users.UsersUseCase;
import com.david.ecommerce.infrastructure.controller.users.request.UserRequest;
import com.david.ecommerce.infrastructure.controller.users.response.UsersResponse;
import com.david.ecommerce.infrastructure.persistence.mappers.users.UsersMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UsersController {
    private final UsersUseCase service;
    private final UsersMapper mapper;


    @GetMapping("/all")
    public ResponseEntity<List<UsersResponse>> listAllUsers() {
        return ResponseEntity.ok(mapper.toResponse(service.findAllUsers()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsersResponse> findUserById(@PathVariable UUID id) {
        return ResponseEntity.ok(mapper.toResponse(service.findUserById(id)));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Void> modifyCategory(@PathVariable UUID id, @Valid @RequestBody UserRequest request) {
        service.updateUser(id, mapper.toDomain(request));
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable UUID id) {
        service.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

}
