package com.david.ecommerce.domain.ports.out.category;

import com.david.ecommerce.domain.model.category.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {
    List<Category> findAll();

    List<Category> findActive();

    Optional<Category> findById(Integer id);

    Category saveCategory(Category category);

    int updateCategory(Integer id, Category category);

    void deleteCategory(Integer id);
}
