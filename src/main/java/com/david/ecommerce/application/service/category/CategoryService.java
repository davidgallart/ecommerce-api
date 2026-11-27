package com.david.ecommerce.application.service.category;

import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.category.Category;
import com.david.ecommerce.domain.ports.in.category.CategoryUseCase;
import com.david.ecommerce.domain.ports.out.category.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService implements CategoryUseCase {
    private final CategoryRepository repository;

    @Override
    public List<Category> findAll() {
        return repository.findAll();
    }

    @Override
    public Category findById(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new NotFoundException("Category not found"));
    }

    @Override
    public Category saveCategory(Category category) {
        return repository.saveCategory(category);
    }

    @Override
    public void updateCategory(Integer id, Category category) {
        repository.updateCategory(id, category);
    }

    @Override
    public void deleteCategory(Integer id) {
        repository.deleteCategory(id);
    }
}
