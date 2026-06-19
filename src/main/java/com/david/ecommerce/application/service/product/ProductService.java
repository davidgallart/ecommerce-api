package com.david.ecommerce.application.service.product;

import com.david.ecommerce.domain.model.product.Product;
import com.david.ecommerce.domain.ports.in.product.ProductUseCase;
import com.david.ecommerce.domain.ports.out.product.ProductRepository;
import com.david.ecommerce.infrastructure.controller.product.request.ProductRequest;
import com.david.ecommerce.infrastructure.persistence.mappers.product.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService implements ProductUseCase {
    private final ProductRepository repository;
    private final ProductMapper mapper;

    @Override
    public List<Product> getAllProducts() {
        return repository.getAllProducts();
    }

    @Override
    public List<Product> getProductsOrderBy(String order, String dir) {
        return repository.getProductsOrderBy(order, dir);
    }

    @Override
    public Product getProductById(UUID id) {
        try {
            return repository.getProductById(id).orElseThrow();

        } catch (RuntimeException e) {
            throw new RuntimeException("Product with id " + id + " not found");
        }
    }

    @Override
    public Product getProductBySlug(String slug) {
        try {
            return repository.getProductBySlug(slug).orElseThrow();

        } catch (RuntimeException e) {
            throw new RuntimeException("Product with SLUG " + slug + " not found");
        }
    }

    @Override
    public Product createProduct(ProductRequest request) {
        return repository.save(mapper.toDomain(request));
    }

    @Override
    public void updateProduct(UUID id, ProductRequest request) {
        int updated = repository.update(id, mapper.toDomain(request));
        if (updated == 0) {
            throw new RuntimeException("Product with id " + id + " not found");
        }
    }
}
