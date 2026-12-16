package com.david.ecommerce.infrastructure.persistence.category;

import com.david.ecommerce.domain.model.category.Category;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.category.CategoryEntity;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.category.CategoryJpaRepository;
import com.david.ecommerce.infrastructure.persistence.mappers.category.CategoryMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryRepositoryImplTest {

    @Mock
    private CategoryJpaRepository jpaRepository;

    @Mock
    private CategoryMapper mapper;

    @InjectMocks
    private CategoryRepositoryImpl repository;

    @Test
    void findAll_ok() {
        List<CategoryEntity> entities = List.of(new CategoryEntity());
        List<Category> categories = List.of(new Category());

        when(jpaRepository.findAll()).thenReturn(entities);
        when(mapper.toDomain(entities)).thenReturn(categories);

        List<Category> result = repository.findAll();

        assertEquals(categories, result);

        verify(jpaRepository).findAll();
        verify(mapper).toDomain(entities);
    }

    @Test
    void findActive_ok() {
        List<CategoryEntity> entities = List.of(new CategoryEntity());
        List<Category> categories = List.of(new Category());

        when(jpaRepository.findByActiveTrue()).thenReturn(entities);
        when(mapper.toDomain(entities)).thenReturn(categories);

        assertEquals(categories, repository.findActive());
    }

    @Test
    void findById_ok() {
        CategoryEntity entity = new CategoryEntity();
        Category category = new Category();

        when(jpaRepository.findById(1))
            .thenReturn(Optional.of(entity));

        when(mapper.toDomain(entity))
            .thenReturn(category);

        Optional<Category> result = repository.findById(1);

        assertTrue(result.isPresent());
        assertEquals(category, result.get());

        verify(jpaRepository).findById(1);
        verify(mapper).toDomain(entity);
    }

    @Test
    void findById_empty() {
        when(jpaRepository.findById(1))
            .thenReturn(Optional.empty());

        Optional<Category> result = repository.findById(1);

        assertTrue(result.isEmpty());

        verify(jpaRepository).findById(1);
    }

    @Test
    void saveCategory_ok() {
        Category category = new Category(
            1,
            "Categoria",
            "categoria",
            "Descripcion",
            true
        );

        CategoryEntity entity = new CategoryEntity();

        when(mapper.toEntity(category))
            .thenReturn(entity);

        when(jpaRepository.save(entity))
            .thenReturn(entity);

        when(mapper.toDomain(entity))
            .thenReturn(category);

        Category result = repository.saveCategory(category);

        assertEquals(category, result);

        verify(mapper).toEntity(category);
        verify(jpaRepository).save(entity);
        verify(mapper).toDomain(entity);
    }

    @Test
    void updateCategory_ok() {
        Category category = new Category(
            1,
            "Categoria",
            "categoria",
            "Descripcion",
            true
        );

        when(jpaRepository.update(
            1,
            category.getName(),
            category.getSlug(),
            category.getDescription(),
            category.getActive()
        )).thenReturn(1);

        assertEquals(1, repository.updateCategory(1, category));

        verify(jpaRepository).update(
            1,
            category.getName(),
            category.getSlug(),
            category.getDescription(),
            category.getActive()
        );
    }

    @Test
    void updateCategory_notFound_returnsZero() {
        Category category = new Category(
            1,
            "Categoria",
            "categoria",
            "Descripcion",
            true
        );

        when(jpaRepository.update(
            1,
            category.getName(),
            category.getSlug(),
            category.getDescription(),
            category.getActive()
        )).thenReturn(0);

        assertEquals(0, repository.updateCategory(1, category));

        verify(jpaRepository).update(
            1,
            category.getName(),
            category.getSlug(),
            category.getDescription(),
            category.getActive()
        );
    }

    @Test
    void deleteCategory_ok() {
        repository.deleteCategory(1);

        verify(jpaRepository).deleteById(1);
    }
}
