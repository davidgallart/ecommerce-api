package com.david.ecommerce.infrastructure.controller.category;

import com.david.ecommerce.domain.ports.in.category.CategoryUseCase;
import com.david.ecommerce.infrastructure.controller.category.request.CategoryRequest;
import com.david.ecommerce.infrastructure.controller.category.response.CategoryResponse;
import com.david.ecommerce.infrastructure.persistence.mappers.category.CategoryMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryUseCase service;
    private final CategoryMapper mapper;


    @GetMapping("/all")
    public ResponseEntity<List<CategoryResponse>> findAllCategories() {
        return ResponseEntity.ok(mapper.toResponse(service.findActive()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> findCategoryById(@PathVariable Integer id) {
        return ResponseEntity.ok(mapper.toResponse(service.findActiveById(id)));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/admin/all")
    public ResponseEntity<List<CategoryResponse>> findAllCategoriesForAdmin() {
        return ResponseEntity.ok(mapper.toResponse(service.findAll()));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/admin/{id}")
    public ResponseEntity<CategoryResponse> findCategoryByIdForAdmin(@PathVariable Integer id) {
        return ResponseEntity.ok(mapper.toResponse(service.findById(id)));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest category) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(mapper.toResponse(service.saveCategory(mapper.toDomain(category))));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Void> modifyCategory(@PathVariable Integer id, @Valid @RequestBody CategoryRequest category) {
        service.updateCategory(id, mapper.toDomain(category));
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Integer id) {
        service.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
