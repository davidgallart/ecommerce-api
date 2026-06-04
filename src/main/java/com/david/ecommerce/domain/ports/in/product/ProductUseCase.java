package com.david.ecommerce.domain.ports.in.product;

import com.david.ecommerce.domain.model.product.Product;
import com.david.ecommerce.infrastructure.controller.product.request.ProductRequest;

import java.util.List;
import java.util.UUID;

public interface ProductUseCase {
    List<Product> getAllProducts();
    List<Product> getProductsOrderBy(String order, String dir);

    Product getProductById(UUID id);

    Product getProductBySlug(String slug);
    Product createProduct (ProductRequest request);
    void updateProduct (UUID id, ProductRequest request);
}
