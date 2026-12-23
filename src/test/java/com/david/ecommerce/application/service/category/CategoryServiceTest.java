package com.david.ecommerce.application.service.category;

import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.category.Category;
import com.david.ecommerce.domain.ports.out.category.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository repository;

    @InjectMocks
    private CategoryService service;

    @Test
    void findAll_ok() {
        Category category = new Category(
            1,
            "Categoria",
            "categoria",
            "Descripcion",
            true
        );

        when(repository.findAll()).thenReturn(List.of(category));

        List<Category> result = service.findAll();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(category, result.getFirst());

        verify(repository).findAll();
    }

    @Test
    void findById_ok() {
        Category category = new Category(
            1,
            "Categoria",
            "categoria",
            "Descripcion",
            true
        );

        when(repository.findById(1)).thenReturn(Optional.of(category));

        Category result = service.findById(1);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Categoria", result.getName());

        verify(repository).findById(1);
    }

    @Test
    void findById_error() {
        when(repository.findById(1)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.findById(1)
        );

        assertEquals("Category not found", exception.getMessage());

        verify(repository).findById(1);
    }

    @Test
    void findActive_ok() {
        Category category = new Category(1, "Categoria", "categoria", "Descripcion", true);

        when(repository.findActive()).thenReturn(List.of(category));

        assertEquals(List.of(category), service.findActive());
        verify(repository, never()).findAll();
    }

    @Test
    void findActiveById_active_ok() {
        Category category = new Category(1, "Categoria", "categoria", "Descripcion", true);

        when(repository.findById(1)).thenReturn(Optional.of(category));

        assertEquals(category, service.findActiveById(1));
    }

    @Test
    void findActiveById_inactive_notFound() {
        Category category = new Category(1, "Categoria", "categoria", "Descripcion", false);

        when(repository.findById(1)).thenReturn(Optional.of(category));

        NotFoundException exception = assertThrows(NotFoundException.class, () -> service.findActiveById(1));

        assertEquals("Category not found", exception.getMessage());
    }

    @Test
    void findActiveById_missing_notFound() {
        when(repository.findById(1)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.findActiveById(1));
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

        when(repository.saveCategory(category)).thenReturn(category);

        Category result = service.saveCategory(category);

        assertNotNull(result);
        assertEquals(category, result);

        verify(repository).saveCategory(category);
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

        when(repository.updateCategory(1, category)).thenReturn(1);

        service.updateCategory(1, category);

        verify(repository).updateCategory(1, category);
    }

    @Test
    void updateCategory_notFound_error() {
        Category category = new Category(1, "Categoria", "categoria", "Descripcion", true);

        when(repository.updateCategory(1, category)).thenReturn(0);

        NotFoundException exception = assertThrows(NotFoundException.class,
            () -> service.updateCategory(1, category));

        assertEquals("Category not found", exception.getMessage());
    }

    @Test
    void deleteCategory_ok() {
        when(repository.findById(1)).thenReturn(Optional.of(new Category()));

        service.deleteCategory(1);

        verify(repository).deleteCategory(1);
    }

    @Test
    void deleteCategory_notFound_error() {
        when(repository.findById(1)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.deleteCategory(1));

        verify(repository, never()).deleteCategory(1);
    }
}
