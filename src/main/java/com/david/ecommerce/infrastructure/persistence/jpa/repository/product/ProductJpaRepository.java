package com.david.ecommerce.infrastructure.persistence.jpa.repository.product;

import com.david.ecommerce.infrastructure.persistence.jpa.entity.product.ProductEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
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
    String UPDATE_PRODUCT_FOR_STOCK = """
        UPDATE products
        SET stock = :stock
         WHERE id = :id
        """;

    String CHANGE_STATUS = """
         UPDATE products
        SET active = :status
         WHERE id = :id
        """;

    @Modifying
    @Transactional
    @Query(value = UPDATE_PRODUCT, nativeQuery = true)
    int update(@Param("id") UUID id, @Param("name") String name,
               @Param("slug") String slug, @Param("description") String description,
               @Param("price") BigDecimal price, @Param("currency") String currency,
               @Param("stock") Integer stock, @Param("sku") String sku,
               @Param("categoryId") Integer categoryId, @Param("updatedAt") Instant updatedAt,
               @Param("active") boolean active);

    @Modifying
    @Transactional
    @Query(value = UPDATE_PRODUCT_FOR_STOCK, nativeQuery = true)
    int updateForStock(@Param("id") UUID id,
                       @Param("stock") Integer stock);

    @Modifying
    @Transactional
    @Query(value = CHANGE_STATUS, nativeQuery = true)
    int changeState(@Param("id") UUID id, @Param("status") boolean status);

    Optional<ProductEntity> findBySlug(String slug);


}
