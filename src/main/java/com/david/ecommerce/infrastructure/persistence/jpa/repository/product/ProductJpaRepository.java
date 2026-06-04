package com.david.ecommerce.infrastructure.persistence.jpa.repository.product;

import com.david.ecommerce.infrastructure.persistence.jpa.entity.product.ProductEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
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
    String FIND_PRODUCTS_ORDERED = """
        select id, name, slug, description,
         price, currency, stock, sku, active,
          category_id, created_at, updated_at
        from products order by :order :dir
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

    @Query(value = FIND_PRODUCTS_ORDERED, nativeQuery = true)
    List<ProductEntity> findAllOrderBy(@Param("order") String order, @Param("dir") String dir);

    Optional<ProductEntity> findBySlug(String slug);


}
