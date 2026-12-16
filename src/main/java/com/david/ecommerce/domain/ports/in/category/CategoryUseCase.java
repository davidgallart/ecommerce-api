package com.david.ecommerce.domain.ports.in.category;

import com.david.ecommerce.domain.model.category.Category;

import java.util.List;

public interface CategoryUseCase {
    List<Category> findAll();
    List<Category> findActive();
    Category findById(Integer id);
    Category findActiveById(Integer id);
    Category saveCategory(Category category);
    void updateCategory(Integer id, Category category);
    void deleteCategory(Integer id);
}
