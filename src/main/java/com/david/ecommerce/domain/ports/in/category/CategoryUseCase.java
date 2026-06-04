package com.david.ecommerce.domain.ports.in.category;

import com.david.ecommerce.domain.model.category.Category;
import com.david.ecommerce.infrastructure.controller.category.request.CategoryRequest;

import java.util.List;

public interface CategoryUseCase {
    List<Category> findAll();
    Category findById(Integer id);
    Category saveCategory(CategoryRequest category);
    void updateCategory(Integer id, CategoryRequest category);
    void deleteCategory(Integer id);
}
