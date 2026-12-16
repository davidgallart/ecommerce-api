package com.david.ecommerce.domain.ports.out.product;

import com.david.ecommerce.domain.model.product.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {
    Page<Product> getAllProducts(Pageable pageable);

    Page<Product> getActiveProducts(Pageable pageable);


    Page<Product> search(String term, Integer categoryId, Pageable pageable);

    Optional<Product> getProductById(UUID id);

    Optional<Product> getProductBySlug(String slug);

    Product save(Product product);

    int update(UUID id, Product product);

    int decreaseStock(UUID id, Integer quantity);

    int increaseStock(UUID id, Integer quantity);

    int toggleStatus(UUID id);
}
