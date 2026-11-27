package com.david.ecommerce.infrastructure.persistence.category;

import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.category.Category;
import com.david.ecommerce.domain.ports.out.category.CategoryRepository;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.category.CategoryEntity;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.category.CategoryJpaRepository;
import com.david.ecommerce.infrastructure.persistence.mappers.category.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CategoryRepositoryImpl implements CategoryRepository {
    private final CategoryJpaRepository repository;
    private final CategoryMapper mapper;

    @Override
    public List<Category> findAll() {
        return mapper.toDomain(repository.findAll());
    }

    @Override
    public Optional<Category> findById(Integer id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Category saveCategory(Category category) {
        CategoryEntity c = repository.save(mapper.toEntity(category));
        return mapper.toDomain(c);
    }

    @Override
    public void updateCategory(Integer id, Category category) {
        int updated = repository.update(id, category.getName(), category.getSlug(), category.getDescription(), category.getActive());
        if (updated == 0) {
            throw new NotFoundException("Category not found");
        }
    }


    @Override
    public void deleteCategory(Integer id) {
        repository.deleteById(id);
    }
}
