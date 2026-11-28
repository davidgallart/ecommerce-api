package com.david.ecommerce.infrastructure.controller.product;

import com.david.ecommerce.domain.model.product.Product;
import com.david.ecommerce.domain.ports.in.product.ProductUseCase;
import com.david.ecommerce.infrastructure.controller.product.request.ProductRequest;
import com.david.ecommerce.infrastructure.controller.product.response.ProductResponse;
import com.david.ecommerce.infrastructure.controller.response.PageResponse;
import com.david.ecommerce.infrastructure.persistence.mappers.product.ProductMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {
    private final ProductUseCase service;
    private final ProductMapper mapper;


    @GetMapping("/all")
    public ResponseEntity<List<ProductResponse>> findAllProducts() {
        return ResponseEntity.ok(mapper.toResponse(service.getAllProducts()));
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponse<ProductResponse>> searchProducts(
        @RequestParam(required = false) String term,
        @RequestParam(required = false) Integer categoryId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size,
        @RequestParam(defaultValue = "name") String sort,
        @RequestParam(defaultValue = "asc") String direction) {

        Sort.Direction dir = direction.equalsIgnoreCase("desc")
            ? Sort.Direction.DESC
            : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(dir, sort));

        Page<Product> result = service.searchProducts(term, categoryId, pageable);

        return ResponseEntity.ok(PageResponse.from(result.map(mapper::toResponse)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> findProductById(@PathVariable UUID id) {
        return ResponseEntity.ok(mapper.toResponse(service.getProductById(id)));
    }

    @GetMapping("/{order}/{dir}")
    public ResponseEntity<List<ProductResponse>> findProductOrdered(@PathVariable String order, @PathVariable String dir) {
        return ResponseEntity.ok(mapper.toResponse(service.getProductsOrderBy(order, dir)));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ProductResponse> findProductBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(mapper.toResponse(service.getProductBySlug(slug)));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(mapper.toResponse(service.createProduct(mapper.toDomain(request))));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateProduct(@PathVariable UUID id, @Valid @RequestBody ProductRequest request) {
        service.updateProduct(id, mapper.toDomain(request));
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/change-status/{id}")
    public ResponseEntity<Void> changeStatusProduct(@PathVariable UUID id) {
        service.changeStatus(id);
        return ResponseEntity.ok().build();
    }
}
