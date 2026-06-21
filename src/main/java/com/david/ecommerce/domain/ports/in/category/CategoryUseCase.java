package com.david.ecommerce.domain.ports.in.category;

import com.david.ecommerce.domain.model.category.Category;
import com.david.ecommerce.infrastructure.controller.category.request.CategoryRequest;

import java.util.List;

public interface CategoryUseCase {
    List<Category> findAll();
    Category findById(Integer id);
    Category saveCategory(Category category);
    void updateCategory(Integer id, Category category);
    void deleteCategory(Integer id);
}
