package com.david.ecommerce.infrastructure.persistence.jpa.repository.product;

import com.david.ecommerce.domain.model.product.Product;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.product.ProductEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface ProductJpaRepository extends JpaRepository<ProductEntity, UUID> {
    String UPDATE_PRODUCT = """
        UPDATE products
        SET name = :name,
         slug = :slug,
         description = :description,
         price = :price,
         currency = :currency,
         stock = :stock,
         sku = :sku,
         category_id = :categoryId,
         updated_at = :updatedAt,
         active = :active
         WHERE id = :id
        """;
    String DECREASE_STOCK = """
        UPDATE products
        SET stock = stock - :quantity
         WHERE id = :id
           AND stock >= :quantity
        """;

    String INCREASE_STOCK = """
        UPDATE products
        SET stock = stock + :quantity
         WHERE id = :id
        """;

    String TOGGLE_STATUS = """
        UPDATE products
        SET active = NOT active
        WHERE id = :id
        """;

    String SEARCH_PRODUCTS = """
        SELECT p.id, p.name, p.slug, p.description, p.price, p.currency, p.stock, p.sku, p.active,
               p.category_id AS categoryId, p.created_at AS createdAt, p.updated_at AS updatedAt
        FROM products p
        WHERE p.active = true
          AND (:categoryId IS NULL OR p.category_id = :categoryId)
          AND (p.name ILIKE :term OR p.slug ILIKE :term OR p.sku ILIKE :term)
        """;

    String COUNT_PRODUCTS = """
        SELECT COUNT(*) FROM products p
        WHERE p.active = true
          AND (:categoryId IS NULL OR p.category_id = :categoryId)
          AND (p.name ILIKE :term OR p.slug ILIKE :term OR p.sku ILIKE :term)
        """;

    @NativeQuery(value = SEARCH_PRODUCTS, countQuery = COUNT_PRODUCTS, sqlResultSetMapping = "Mapping.Product")
    Page<Product> searchProducts(@Param("term") String term,
                                 @Param("categoryId") Integer categoryId,
                                 Pageable pageable);

    @Modifying
    @Transactional
    @Query(value = UPDATE_PRODUCT, nativeQuery = true)
    int update(@Param("id") UUID id, @Param("name") String name,
               @Param("slug") String slug, @Param("description") String description,
               @Param("price") Long price, @Param("currency") String currency,
               @Param("stock") Integer stock, @Param("sku") String sku,
               @Param("categoryId") Integer categoryId, @Param("updatedAt") Instant updatedAt,
               @Param("active") boolean active);

    @Modifying
    @Transactional
    @Query(value = DECREASE_STOCK, nativeQuery = true)
    int decreaseStock(@Param("id") UUID id, @Param("quantity") Integer quantity);

    @Modifying
    @Transactional
    @Query(value = INCREASE_STOCK, nativeQuery = true)
    int increaseStock(@Param("id") UUID id, @Param("quantity") Integer quantity);

    @Modifying
    @Transactional
    @Query(value = TOGGLE_STATUS, nativeQuery = true)
    int toggleStatus(@Param("id") UUID id);

    Optional<ProductEntity> findBySlug(String slug);

    Page<ProductEntity> findByActiveTrue(Pageable pageable);

}
