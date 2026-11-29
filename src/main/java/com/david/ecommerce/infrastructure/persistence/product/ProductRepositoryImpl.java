package com.david.ecommerce.infrastructure.persistence.product;

import com.david.ecommerce.domain.model.product.Product;
import com.david.ecommerce.domain.ports.out.product.ProductRepository;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.product.ProductEntity;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.product.ProductJpaRepository;
import com.david.ecommerce.infrastructure.persistence.mappers.product.ProductMapper;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProductRepositoryImpl implements ProductRepository {
    private final ProductJpaRepository repository;
    private final ProductMapper mapper;

    private static final Map<String, String> SORT_COLUMNS = Map.of(
        "createdAt", "created_at",
        "updatedAt", "updated_at"
    );

    @Override
    public List<Product> getAllProducts() {
        return mapper.toDomain(repository.findAll());
    }

    @Override
    public List<Product> getProductsOrderBy(String order, String dir) {
        List<Product> result = new ArrayList<>();
        if (dir.equalsIgnoreCase("desc")) {
            result = mapper.toDomain(repository.findAll(Sort.by(Sort.Direction.DESC, order)));
        } else {
            result = mapper.toDomain(repository.findAll(Sort.by(Sort.Direction.ASC, order)));

        }
        return result;

    }

    @Override
    public Page<Product> search(String term, Integer categoryId, Pageable pageable) {
        String pattern = (term == null || term.isBlank())
            ? "%"
            : "%" + term.strip() + "%";
        return repository.searchProducts(pattern, categoryId, toColumnSort(pageable))
            .map(mapper::toDomain);
    }

    @Override
    public Optional<Product> getProductById(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Product> getProductBySlug(String slug) {
        return repository.findBySlug(slug).map(mapper::toDomain);
    }

    @Override
    @Transactional
    public Product save(Product product) {
        ProductEntity entity = mapper.toEntity(product);
        entity.setId(UUID.randomUUID());
        entity.setCreatedAt(Instant.now());

        return mapper.toDomain(repository.save(entity));
    }

    @Override
    public int update(UUID id, Product product) {
        return repository.update(id, product.getName(),
            product.getSlug(), product.getDescription(),
            product.getPrice(), product.getCurrency(),
            product.getStock(), product.getSku(),
            product.getCategoryId(), Instant.now(),
            product.getActive());
    }

    @Override
    public int decreaseStock(UUID id, Integer quantity) {
        return repository.decreaseStock(id, quantity);
    }

    @Override
    public int increaseStock(UUID id, Integer quantity) {
        return repository.increaseStock(id, quantity);
    }

    @Override
    public int changeStatus(UUID id, boolean status) {
        return repository.changeState(id, status);
    }

    private Pageable toColumnSort(Pageable pageable) {
        Sort sort = Sort.by(pageable.getSort().stream()
            .map(order -> order.withProperty(SORT_COLUMNS.getOrDefault(order.getProperty(), order.getProperty())))
            .toList());
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }
}
