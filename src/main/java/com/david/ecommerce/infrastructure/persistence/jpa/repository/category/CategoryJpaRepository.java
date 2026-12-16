package com.david.ecommerce.infrastructure.persistence.jpa.repository.category;

import com.david.ecommerce.infrastructure.persistence.jpa.entity.category.CategoryEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CategoryJpaRepository extends JpaRepository<CategoryEntity, Integer> {

    List<CategoryEntity> findByActiveTrue();


    String UPDATE_CATEGORY = """
        UPDATE categories
        SET name = :name,
         slug = :slug,
         description = :description,
         active = :active
         WHERE id = :id
        """;

    @Modifying
    @Transactional
    @Query(value = UPDATE_CATEGORY, nativeQuery = true)
    int update(@Param("id") Integer id, @Param("name") String name,
               @Param("slug") String slug, @Param("description") String description,
               @Param("active") boolean active);
}
