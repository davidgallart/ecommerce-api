package com.david.ecommerce.infrastructure.persistence.jpa.repository.product;

import com.david.ecommerce.infrastructure.persistence.jpa.entity.product.ProductEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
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

    String CHANGE_STATUS = """
         UPDATE products
        SET active = :status
         WHERE id = :id
        """;

    String SEARCH_PRODUCTS = """
        SELECT p.* FROM products p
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

    @Query(value = SEARCH_PRODUCTS, countQuery = COUNT_PRODUCTS, nativeQuery = true)
    Page<ProductEntity> searchProducts(@Param("term") String term,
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
    @Query(value = CHANGE_STATUS, nativeQuery = true)
    int changeState(@Param("id") UUID id, @Param("status") boolean status);

    Optional<ProductEntity> findBySlug(String slug);


}
