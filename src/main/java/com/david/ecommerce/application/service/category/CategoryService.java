package com.david.ecommerce.application.service.category;

import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.category.Category;
import com.david.ecommerce.domain.ports.in.category.CategoryUseCase;
import com.david.ecommerce.domain.ports.out.category.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService implements CategoryUseCase {
    private static final String CATEGORY_NOT_FOUND = "Category not found";

    private final CategoryRepository repository;

    @Override
    public List<Category> findAll() {
        return repository.findAll();
    }

    @Override
    public List<Category> findActive() {
        return repository.findActive();
    }

    @Override
    public Category findById(Integer id) {
        return repository.findById(id)
            .orElseThrow(() -> new NotFoundException(CATEGORY_NOT_FOUND));
    }

    @Override
    public Category findActiveById(Integer id) {
        return repository.findById(id)
            .filter(category -> Boolean.TRUE.equals(category.getActive()))
            .orElseThrow(() -> new NotFoundException(CATEGORY_NOT_FOUND));
    }

    @Override
    @Transactional
    public Category saveCategory(Category category) {
        return repository.saveCategory(category);
    }

    @Override
    @Transactional
    public void updateCategory(Integer id, Category category) {
        if (repository.updateCategory(id, category) == 0) {
            throw new NotFoundException(CATEGORY_NOT_FOUND);
        }
    }

    @Override
    @Transactional
    public void deleteCategory(Integer id) {
        findById(id);
        repository.deleteCategory(id);
    }
}
