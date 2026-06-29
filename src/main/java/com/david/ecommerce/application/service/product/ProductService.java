package com.david.ecommerce.application.service.product;

import com.david.ecommerce.domain.model.product.Product;
import com.david.ecommerce.domain.ports.in.product.ProductUseCase;
import com.david.ecommerce.domain.ports.out.product.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService implements ProductUseCase {
    private final ProductRepository repository;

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
    public Product createProduct(Product request) {
        return repository.save(request);
    }

    @Override
    public void updateProduct(UUID id, Product request) {
        int updated = repository.update(id, request);
        if (updated == 0) {
            throw new RuntimeException("Product with id " + id + " not found");
        }
    }

    @Override
    public void changeStatus(UUID id) {
        Product product = repository.getProductById(id).orElseThrow();
        repository.changeStatus(id, !product.getActive());

    }
}
