package com.david.ecommerce.infrastructure.controller.category;

import com.david.ecommerce.domain.ports.in.category.CategoryUseCase;
import com.david.ecommerce.infrastructure.controller.category.request.CategoryRequest;
import com.david.ecommerce.infrastructure.controller.category.response.CategoryResponse;
import com.david.ecommerce.infrastructure.persistence.mappers.category.CategoryMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@Tag(name = "Categories")
@ApiResponse(responseCode = "429", description = "Too many requests")
@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryUseCase service;
    private final CategoryMapper mapper;

    @Operation(summary = "List categories", description = "Active categories. No login required.")
    @ApiResponse(responseCode = "200", description = "List of categories")
    @SecurityRequirements
    @GetMapping("/all")
    public ResponseEntity<List<CategoryResponse>> findAllCategories() {
        return ResponseEntity.ok(mapper.toResponse(service.findActive()));
    }

    @Operation(summary = "Get a category", description = "Active category by id. No login required.")
    @ApiResponse(responseCode = "200", description = "Category found")
    @ApiResponse(responseCode = "404", description = "Category not found or deactivated")
    @SecurityRequirements
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> findCategoryById(@PathVariable Integer id) {
        return ResponseEntity.ok(mapper.toResponse(service.findActiveById(id)));
    }

    @Operation(summary = "List all categories (admin)", description = "Includes deactivated categories.")
    @ApiResponse(responseCode = "200", description = "List of categories")
    @ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/admin/all")
    public ResponseEntity<List<CategoryResponse>> findAllCategoriesForAdmin() {
        return ResponseEntity.ok(mapper.toResponse(service.findAll()));
    }

    @Operation(summary = "Get any category (admin)", description = "Returns the category even if it is deactivated.")
    @ApiResponse(responseCode = "200", description = "Category found")
    @ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @ApiResponse(responseCode = "404", description = "Category not found")
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/admin/{id}")
    public ResponseEntity<CategoryResponse> findCategoryByIdForAdmin(@PathVariable Integer id) {
        return ResponseEntity.ok(mapper.toResponse(service.findById(id)));
    }

    @Operation(summary = "Create a category (admin)")
    @ApiResponse(responseCode = "201", description = "Category created")
    @ApiResponse(responseCode = "400", description = "Invalid values")
    @ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @ApiResponse(responseCode = "409", description = "Name or slug already in use")
    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest category) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(mapper.toResponse(service.saveCategory(mapper.toDomain(category))));
    }

    @Operation(summary = "Update a category (admin)",
        description = "Replaces all the fields. Set active to false to hide it from the public catalog.")
    @ApiResponse(responseCode = "204", description = "Category updated")
    @ApiResponse(responseCode = "400", description = "Invalid values")
    @ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @ApiResponse(responseCode = "404", description = "Category not found")
    @ApiResponse(responseCode = "409", description = "Name or slug already in use")
    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Void> modifyCategory(@PathVariable Integer id, @Valid @RequestBody CategoryRequest category) {
        service.updateCategory(id, mapper.toDomain(category));
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Delete a category (admin)",
        description = "Permanently deletes the category. Fails if it still has products: deactivate it instead.")
    @ApiResponse(responseCode = "204", description = "Category deleted")
    @ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @ApiResponse(responseCode = "404", description = "Category not found")
    @ApiResponse(responseCode = "409", description = "The category still has products")
    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Integer id) {
        service.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
