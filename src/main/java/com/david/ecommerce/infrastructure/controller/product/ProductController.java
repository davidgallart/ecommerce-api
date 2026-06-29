package com.david.ecommerce.infrastructure.controller.product;

import com.david.ecommerce.domain.model.product.Product;
import com.david.ecommerce.domain.ports.in.product.ProductUseCase;
import com.david.ecommerce.infrastructure.controller.product.request.ProductRequest;
import com.david.ecommerce.infrastructure.persistence.mappers.product.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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
    public ResponseEntity<List<Product>> findAllProducts() {

        return ResponseEntity.ok(service.getAllProducts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> findProductById(@PathVariable UUID id) {

        return ResponseEntity.ok(service.getProductById(id));
    }

    @GetMapping("/{order}/{dir}")
    public ResponseEntity<List<Product>> findProductOrdered(@PathVariable String order, @PathVariable String dir) {

        return ResponseEntity.ok(service.getProductsOrderBy(order, dir));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<Product> findProductBySlug(@PathVariable String slug) {

        return ResponseEntity.ok(service.getProductBySlug(slug));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/create")
    public ResponseEntity<Product> createProduct(@RequestBody ProductRequest request) {

        return ResponseEntity.ok(service.createProduct(mapper.toDomain(request)));
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateProduct(@PathVariable UUID id, @RequestBody ProductRequest request) {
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
