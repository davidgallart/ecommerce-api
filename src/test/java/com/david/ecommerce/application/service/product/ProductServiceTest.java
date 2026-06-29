package com.david.ecommerce.application.service.product;

import com.david.ecommerce.domain.model.product.Product;
import com.david.ecommerce.domain.ports.out.product.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    @Test
    void getAllProducts_ok() {
        Product product = new Product(
            UUID.randomUUID(),
            "Producto",
            "producto",
            "Descripcion",
            BigDecimal.TEN,
            "EUR",
            10,
            "SKU001",
            true,
            1,
            Instant.now(),
            Instant.now()
        );

        when(repository.getAllProducts()).thenReturn(List.of(product));

        List<Product> result = service.getAllProducts();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(product, result.get(0));

        verify(repository).getAllProducts();
    }

    @Test
    void getProductsOrderBy_ok() {
        Product product = new Product(
            UUID.randomUUID(),
            "Producto",
            "producto",
            "Descripcion",
            BigDecimal.TEN,
            "EUR",
            10,
            "SKU001",
            true,
            1,
            Instant.now(),
            Instant.now()
        );

        when(repository.getProductsOrderBy("name", "asc"))
            .thenReturn(List.of(product));

        List<Product> result = service.getProductsOrderBy("name", "asc");

        assertNotNull(result);
        assertEquals(1, result.size());

        verify(repository).getProductsOrderBy("name", "asc");
    }

    @Test
    void getProductById_ok() {
        UUID id = UUID.randomUUID();

        Product product = new Product(
            id,
            "Producto",
            "producto",
            "Descripcion",
            BigDecimal.TEN,
            "EUR",
            10,
            "SKU001",
            true,
            1,
            Instant.now(),
            Instant.now()
        );

        when(repository.getProductById(id)).thenReturn(Optional.of(product));

        Product result = service.getProductById(id);

        assertNotNull(result);
        assertEquals(id, result.getId());

        verify(repository).getProductById(id);
    }

    @Test
    void getProductById_error() {
        UUID id = UUID.randomUUID();

        when(repository.getProductById(id)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.getProductById(id)
        );

        assertEquals("Product with id " + id + " not found", exception.getMessage());

        verify(repository).getProductById(id);
    }

    @Test
    void getProductBySlug_ok() {
        String slug = "producto";

        Product product = new Product(
            UUID.randomUUID(),
            "Producto",
            slug,
            "Descripcion",
            BigDecimal.TEN,
            "EUR",
            10,
            "SKU001",
            true,
            1,
            Instant.now(),
            Instant.now()
        );

        when(repository.getProductBySlug(slug)).thenReturn(Optional.of(product));

        Product result = service.getProductBySlug(slug);

        assertNotNull(result);
        assertEquals(slug, result.getSlug());

        verify(repository).getProductBySlug(slug);
    }

    @Test
    void getProductBySlug_error() {
        String slug = "producto";

        when(repository.getProductBySlug(slug)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.getProductBySlug(slug)
        );

        assertEquals("Product with SLUG " + slug + " not found", exception.getMessage());

        verify(repository).getProductBySlug(slug);
    }

    @Test
    void createProduct_ok() {
        Product product = new Product(
            UUID.randomUUID(),
            "Producto",
            "producto",
            "Descripcion",
            BigDecimal.TEN,
            "EUR",
            10,
            "SKU001",
            true,
            1,
            Instant.now(),
            Instant.now()
        );

        when(repository.save(product)).thenReturn(product);

        Product result = service.createProduct(product);

        assertNotNull(result);
        assertEquals(product, result);

        verify(repository).save(product);
    }

    @Test
    void updateProduct_ok() {
        UUID id = UUID.randomUUID();

        Product product = new Product(
            id,
            "Producto",
            "producto",
            "Descripcion",
            BigDecimal.TEN,
            "EUR",
            10,
            "SKU001",
            true,
            1,
            Instant.now(),
            Instant.now()
        );

        when(repository.update(id, product)).thenReturn(1);

        assertDoesNotThrow(() -> service.updateProduct(id, product));

        verify(repository).update(id, product);
    }

    @Test
    void updateProduct_error() {
        UUID id = UUID.randomUUID();

        Product product = new Product(
            id,
            "Producto",
            "producto",
            "Descripcion",
            BigDecimal.TEN,
            "EUR",
            10,
            "SKU001",
            true,
            1,
            Instant.now(),
            Instant.now()
        );

        when(repository.update(id, product)).thenReturn(0);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.updateProduct(id, product)
        );

        assertEquals("Product with id " + id + " not found", exception.getMessage());

        verify(repository).update(id, product);
    }

    @Test
    void changeStatus_ok() {
        UUID id = UUID.randomUUID();

        Product product = new Product();
        product.setId(id);
        product.setActive(true);

        when(repository.getProductById(id))
            .thenReturn(Optional.of(product));

        service.changeStatus(id);

        verify(repository).getProductById(id);
        verify(repository).changeStatus(id, false);
    }

    @Test
    void changeStatus_notFound() {
        UUID id = UUID.randomUUID();

        when(repository.getProductById(id))
            .thenReturn(Optional.empty());

        assertThrows(
            NoSuchElementException.class,
            () -> service.changeStatus(id)
        );

        verify(repository).getProductById(id);
        verify(repository, never()).changeStatus(any(), anyBoolean());
    }
}
