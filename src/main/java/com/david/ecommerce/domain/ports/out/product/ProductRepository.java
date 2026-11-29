package com.david.ecommerce.domain.ports.out.product;

import com.david.ecommerce.domain.model.product.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {
    List<Product> getAllProducts();

    List<Product> getProductsOrderBy(String order, String dir);

    Page<Product> search(String term, Integer categoryId, Pageable pageable);

    Optional<Product> getProductById(UUID id);

    Optional<Product> getProductBySlug(String slug);

    Product save(Product product);

    int update(UUID id, Product product);

    int decreaseStock(UUID id, Integer quantity);

    int increaseStock(UUID id, Integer quantity);

    int changeStatus(UUID id, boolean status);
}
