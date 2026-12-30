package com.david.ecommerce.infrastructure.controller.product;

import com.david.ecommerce.domain.model.product.Product;
import com.david.ecommerce.domain.ports.in.product.ProductUseCase;
import com.david.ecommerce.infrastructure.controller.PageRequests;
import com.david.ecommerce.infrastructure.controller.product.request.ProductRequest;
import com.david.ecommerce.infrastructure.controller.product.request.StockChangeRequest;
import com.david.ecommerce.infrastructure.controller.product.request.UpdateProductRequest;
import com.david.ecommerce.infrastructure.controller.product.response.ProductResponse;
import com.david.ecommerce.infrastructure.controller.response.PageResponse;
import com.david.ecommerce.infrastructure.persistence.mappers.product.ProductMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Products")
@ApiResponse(responseCode = "429", description = "Too many requests")
@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {
    private static final String PAGE = "Page number, starting at 0";
    private static final String SIZE = "Page size, between 1 and 100";
    private static final String SORT = "Sort field: name, price, stock, createdAt or updatedAt";
    private static final String DIRECTION = "Sort direction: asc or desc";

    private final ProductUseCase service;
    private final ProductMapper mapper;

    @Operation(summary = "List products", description = "Paginated list of active products. No login required.")
    @ApiResponse(responseCode = "200", description = "Page of products")
    @ApiResponse(responseCode = "400", description = "Invalid sort field")
    @SecurityRequirements
    @GetMapping("/all")
    public ResponseEntity<PageResponse<ProductResponse>> findAllProducts(
        @Parameter(description = PAGE) @RequestParam(defaultValue = "0") int page,
        @Parameter(description = SIZE) @RequestParam(defaultValue = "20") int size,
        @Parameter(description = SORT) @RequestParam(defaultValue = "name") String sort,
        @Parameter(description = DIRECTION) @RequestParam(defaultValue = "asc") String direction) {
        Pageable pageable = PageRequests.of(page, size, sort, direction);
        return ResponseEntity.ok(PageResponse.from(service.getActiveProducts(pageable).map(mapper::toResponse)));
    }

    @Operation(summary = "List all products (admin)", description = "Paginated list including deactivated products.")
    @ApiResponse(responseCode = "200", description = "Page of products")
    @ApiResponse(responseCode = "400", description = "Invalid sort field")
    @ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/admin/all")
    public ResponseEntity<PageResponse<ProductResponse>> findAllProductsForAdmin(
        @Parameter(description = PAGE) @RequestParam(defaultValue = "0") int page,
        @Parameter(description = SIZE) @RequestParam(defaultValue = "20") int size,
        @Parameter(description = SORT) @RequestParam(defaultValue = "name") String sort,
        @Parameter(description = DIRECTION) @RequestParam(defaultValue = "asc") String direction) {
        Pageable pageable = PageRequests.of(page, size, sort, direction);
        return ResponseEntity.ok(PageResponse.from(service.getAllProducts(pageable).map(mapper::toResponse)));
    }

    @Operation(summary = "Get any product (admin)", description = "Returns the product even if it is deactivated.")
    @ApiResponse(responseCode = "200", description = "Product found")
    @ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @ApiResponse(responseCode = "404", description = "Product not found")
    @PreAuthorize("hasAuthority('ADMIN')")
    @GetMapping("/admin/{id}")
    public ResponseEntity<ProductResponse> findProductByIdForAdmin(@PathVariable UUID id) {
        return ResponseEntity.ok(mapper.toResponse(service.getProductById(id)));
    }

    @Operation(summary = "Search products",
        description = "Active products whose name, slug or SKU contain the term (case-insensitive), "
            + "optionally filtered by category. No login required.")
    @ApiResponse(responseCode = "200", description = "Page of matching products")
    @ApiResponse(responseCode = "400", description = "Invalid sort field")
    @SecurityRequirements
    @GetMapping("/search")
    public ResponseEntity<PageResponse<ProductResponse>> searchProducts(
        @Parameter(description = "Text to search in name, slug or SKU. Empty returns all") @RequestParam(required = false) String term,
        @Parameter(description = "Only products of this category") @RequestParam(required = false) Integer categoryId,
        @Parameter(description = PAGE) @RequestParam(defaultValue = "0") int page,
        @Parameter(description = SIZE) @RequestParam(defaultValue = "20") int size,
        @Parameter(description = SORT) @RequestParam(defaultValue = "name") String sort,
        @Parameter(description = DIRECTION) @RequestParam(defaultValue = "asc") String direction) {

        Pageable pageable = PageRequests.of(page, size, sort, direction);

        Page<Product> result = service.searchProducts(term, categoryId, pageable);

        return ResponseEntity.ok(PageResponse.from(result.map(mapper::toResponse)));
    }

    @Operation(summary = "Get a product", description = "Active product by id. No login required.")
    @ApiResponse(responseCode = "200", description = "Product found")
    @ApiResponse(responseCode = "404", description = "Product not found or deactivated")
    @SecurityRequirements
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> findProductById(@PathVariable UUID id) {
        return ResponseEntity.ok(mapper.toResponse(service.getActiveProductById(id)));
    }

    @Operation(summary = "Get a product by slug", description = "Active product by its URL slug. No login required.")
    @ApiResponse(responseCode = "200", description = "Product found")
    @ApiResponse(responseCode = "404", description = "Product not found or deactivated")
    @SecurityRequirements
    @GetMapping("/slug/{slug}")
    public ResponseEntity<ProductResponse> findProductBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(mapper.toResponse(service.getActiveProductBySlug(slug)));
    }

    @Operation(summary = "Create a product (admin)", description = "Price is sent in euros, e.g. 19.99. Only EUR is supported.")
    @ApiResponse(responseCode = "201", description = "Product created")
    @ApiResponse(responseCode = "400", description = "Invalid values")
    @ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @ApiResponse(responseCode = "409", description = "Slug or SKU already in use, or category does not exist")
    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(mapper.toResponse(service.createProduct(mapper.toDomain(request))));
    }

    @Operation(summary = "Update a product (admin)", description = "Replaces all the fields of the product except the stock. Only EUR is supported.")
    @ApiResponse(responseCode = "200", description = "Product updated")
    @ApiResponse(responseCode = "400", description = "Invalid values")
    @ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @ApiResponse(responseCode = "404", description = "Product not found")
    @ApiResponse(responseCode = "409", description = "Slug or SKU already in use, or category does not exist")
    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateProduct(@PathVariable UUID id, @Valid @RequestBody UpdateProductRequest request) {
        service.updateProduct(id, mapper.toDomain(request));
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Add or remove stock (admin)",
        description = "Adds the units to the current stock, e.g. 10 for a delivery or -3 for broken items.")
    @ApiResponse(responseCode = "200", description = "Product with its new stock")
    @ApiResponse(responseCode = "400", description = "Missing change, 0 or out of range")
    @ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @ApiResponse(responseCode = "404", description = "Product not found")
    @ApiResponse(responseCode = "422", description = "The stock would be negative")
    @PreAuthorize("hasAuthority('ADMIN')")
    @PatchMapping("/{id}/stock")
    public ResponseEntity<ProductResponse> changeStock(@PathVariable UUID id, @Valid @RequestBody StockChangeRequest request) {
        return ResponseEntity.ok(mapper.toResponse(service.changeStock(id, request.change())));
    }

    @Operation(summary = "Activate or deactivate a product (admin)",
        description = "Toggles the status. Deactivated products are hidden from the public catalog and cannot be bought.")
    @ApiResponse(responseCode = "200", description = "Status changed")
    @ApiResponse(responseCode = "401", description = "Missing or invalid JWT")
    @ApiResponse(responseCode = "403", description = "Not an admin")
    @ApiResponse(responseCode = "404", description = "Product not found")
    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/change-status/{id}")
    public ResponseEntity<Void> changeStatusProduct(@PathVariable UUID id) {
        service.changeStatus(id);
        return ResponseEntity.ok().build();
    }
}
