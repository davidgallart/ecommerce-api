package com.david.ecommerce.application.service.category;

import com.david.ecommerce.domain.model.category.Category;
import com.david.ecommerce.domain.ports.in.category.CategoryUseCase;
import com.david.ecommerce.domain.ports.out.category.CategoryRepository;
import com.david.ecommerce.infrastructure.controller.category.request.CategoryRequest;
import com.david.ecommerce.infrastructure.persistence.mappers.category.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService implements CategoryUseCase {
    private final CategoryRepository repository;
    private final CategoryMapper mapper;

    @Override
    public List<Category> findAll() {
        return repository.findAll();
    }

    @Override
    public Category findById(Integer id) {
        try {
            return repository.findById(id).get();

        } catch (Exception e) {
            throw new RuntimeException("Category not found");
        }
    }

    @Override
    public Category saveCategory(CategoryRequest category) {
        return repository.saveCategory(mapper.toDomain(category));

    }

    @Override
    public void updateCategory(Integer id, CategoryRequest category) {

        repository.updateCategory(id, mapper.toDomain(category));


    }

    @Override
    public void deleteCategory(Integer id) {

        repository.deleteCategory(id);


    }
}
