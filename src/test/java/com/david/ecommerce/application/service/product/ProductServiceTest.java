package com.david.ecommerce.application.service.product;

import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.domain.model.order.OrderTotalItems;
import com.david.ecommerce.domain.exceptions.BusinessRuleViolationException;
import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.domain.model.order.OrderItem;
import com.david.ecommerce.domain.model.product.Product;
import com.david.ecommerce.domain.ports.out.product.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.Instant;
import java.util.List;
import com.david.ecommerce.domain.exceptions.NotFoundException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    @Test
    void getAllProducts_ok_sortsByNameByDefault() {
        Product product = new Product();
        Pageable sanitized = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "name"));
        Page<Product> page = new PageImpl<>(List.of(product), sanitized, 1);

        when(repository.getAllProducts(sanitized)).thenReturn(page);

        Page<Product> result = service.getAllProducts(PageRequest.of(0, 20));

        assertEquals(page, result);
    }

    @Test
    void getAllProducts_invalidSortField_fallsBackToName() {
        Pageable sanitized = PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "name"));
        Page<Product> page = new PageImpl<>(List.of(), sanitized, 0);

        when(repository.getAllProducts(sanitized)).thenReturn(page);

        Page<Product> result = service.getAllProducts(PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "sku")));

        assertEquals(page, result);
    }

    @Test
    void getProductById_ok() {
        UUID id = UUID.randomUUID();

        Product product = new Product(
            id,
            "Producto",
            "producto",
            "Descripcion",
            1000L,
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
    void getActiveProducts_ok_sortsByNameByDefault() {
        Pageable sanitized = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "name"));
        Page<Product> page = new PageImpl<>(List.of(createProduct()), sanitized, 1);

        when(repository.getActiveProducts(sanitized)).thenReturn(page);

        assertEquals(page, service.getActiveProducts(PageRequest.of(0, 20)));
        verify(repository, never()).getAllProducts(any());
    }

    @Test
    void getActiveProductById_active_ok() {
        Product product = createProduct();

        when(repository.getProductById(product.getId())).thenReturn(Optional.of(product));

        assertEquals(product, service.getActiveProductById(product.getId()));
    }

    @Test
    void getActiveProductById_inactive_notFound() {
        Product product = createProduct();
        product.setActive(false);

        when(repository.getProductById(product.getId())).thenReturn(Optional.of(product));

        NotFoundException exception = assertThrows(
            NotFoundException.class,
            () -> service.getActiveProductById(product.getId())
        );

        assertEquals("Product with id " + product.getId() + " not found", exception.getMessage());
    }

    @Test
    void getActiveProductById_missing_notFound() {
        UUID id = UUID.randomUUID();

        when(repository.getProductById(id)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.getActiveProductById(id));
    }

    @Test
    void getActiveProductBySlug_active_ok() {
        Product product = createProduct();

        when(repository.getProductBySlug("producto")).thenReturn(Optional.of(product));

        Product result = service.getActiveProductBySlug("producto");

        assertEquals("producto", result.getSlug());
    }

    @Test
    void getActiveProductBySlug_inactive_notFound() {
        Product product = createProduct();
        product.setActive(false);

        when(repository.getProductBySlug("producto")).thenReturn(Optional.of(product));

        NotFoundException exception = assertThrows(
            NotFoundException.class,
            () -> service.getActiveProductBySlug("producto")
        );

        assertEquals("Product with SLUG producto not found", exception.getMessage());
    }

    @Test
    void getActiveProductBySlug_missing_notFound() {
        String slug = "producto";

        when(repository.getProductBySlug(slug)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> service.getActiveProductBySlug(slug)
        );

        assertEquals("Product with SLUG " + slug + " not found", exception.getMessage());
    }

    @Test
    void createProduct_ok() {
        Product product = new Product(
            UUID.randomUUID(),
            "Producto",
            "producto",
            "Descripcion",
            1000L,
            "EUR",
            10,
            "SKU001",
            true,
            1,
            Instant.now(),
            Instant.now()
        );

        when(repository.save(product)).thenReturn(product);

        Instant before = Instant.now();
        UUID originalId = product.getId();

        Product result = service.createProduct(product);

        assertNotNull(result);
        assertEquals(product, result);
        assertNotNull(product.getId());
        assertNotEquals(originalId, product.getId());
        assertFalse(product.getCreatedAt().isBefore(before));
        assertEquals(product.getCreatedAt(), product.getUpdatedAt());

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
            1000L,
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
            1000L,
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

        when(repository.toggleStatus(id)).thenReturn(1);

        service.changeStatus(id);

        verify(repository).toggleStatus(id);
    }

    @Test
    void changeStatus_notFound() {
        UUID id = UUID.randomUUID();

        when(repository.toggleStatus(id)).thenReturn(0);

        assertThrows(
            NotFoundException.class,
            () -> service.changeStatus(id)
        );
    }

    private Product createProduct() {
        return new Product(
            UUID.randomUUID(),
            "Producto",
            "producto",
            "Descripcion",
            1000L,
            "EUR",
            10,
            "SKU001",
            true,
            1,
            Instant.now(),
            Instant.now()
        );
    }

    @Test
    void searchProducts_ok() {
        Product product = createProduct();
        Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "name"));
        Page<Product> productPage = new PageImpl<>(List.of(product), pageable, 1);

        when(repository.search("iphone", 3, pageable))
            .thenReturn(productPage);

        Page<Product> result = service.searchProducts("iphone", 3, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(product, result.getContent().get(0));

        verify(repository).search("iphone", 3, pageable);
    }

    @Test
    void searchProducts_sinFiltros_ok() {
        Pageable frontendPageable = PageRequest.of(0, 20);
        Page<Product> productPage = new PageImpl<>(List.of(), frontendPageable, 0);

        when(repository.search(null, null,
            PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "name"))))
            .thenReturn(productPage);

        Page<Product> result = service.searchProducts(null, null, frontendPageable);

        assertNotNull(result);
        assertEquals(0, result.getTotalElements());

        verify(repository).search(null, null,
            PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "name")));
    }

    @Test
    void searchProducts_sortInvalido_seUsaName() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "hack"));
        Page<Product> productPage = new PageImpl<>(List.of(), pageable, 0);

        when(repository.search(any(), any(), any(Pageable.class)))
            .thenReturn(productPage);

        service.searchProducts("x", null, pageable);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).search(eq("x"), isNull(), captor.capture());

        Sort.Order order = captor.getValue().getSort().iterator().next();
        assertEquals("name", order.getProperty());
        assertEquals(Sort.Direction.DESC, order.getDirection());
    }

    @Test
    void searchProducts_sortCreatedAt_seMantiene() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Product> productPage = new PageImpl<>(List.of(), pageable, 0);

        when(repository.search(any(), any(), any(Pageable.class)))
            .thenReturn(productPage);

        service.searchProducts("x", null, pageable);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).search(eq("x"), isNull(), captor.capture());

        Sort.Order order = captor.getValue().getSort().iterator().next();
        assertEquals("createdAt", order.getProperty());
        assertEquals(Sort.Direction.DESC, order.getDirection());
    }

    @Test
    void searchProducts_sinSort_seUsaNameAsc() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> productPage = new PageImpl<>(List.of(), pageable, 0);

        when(repository.search(any(), any(), any(Pageable.class)))
            .thenReturn(productPage);

        service.searchProducts("x", null, pageable);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).search(eq("x"), isNull(), captor.capture());

        Sort sort = captor.getValue().getSort();
        assertTrue(sort.isSorted());
        Sort.Order order = sort.iterator().next();
        assertEquals("name", order.getProperty());
        assertEquals(Sort.Direction.ASC, order.getDirection());
    }

    @Test
    void restoreStock_increasesStockOfEachItem() {
        UUID productA = UUID.randomUUID();
        UUID productB = UUID.randomUUID();
        List<OrderItem> items = List.of(
            new OrderItem(UUID.randomUUID(), UUID.randomUUID(), productA, "A", 1000L, 2, 2000L),
            new OrderItem(UUID.randomUUID(), UUID.randomUUID(), productB, "B", 500L, 3, 1500L)
        );

        service.restoreStock(items);

        verify(repository).increaseStock(productA, 2);
        verify(repository).increaseStock(productB, 3);
    }

    @Test
    void checkoutCart_decreasesStockAndBuildsItems() {
        Product product = createProduct();
        UUID orderId = UUID.randomUUID();
        CartItem item = new CartItem(null, product.getId(), 3, 1000L, "EUR");

        when(repository.getProductById(product.getId())).thenReturn(Optional.of(product));
        when(repository.decreaseStock(product.getId(), 3)).thenReturn(1);

        OrderTotalItems result = service.checkoutCart(List.of(item), orderId);

        assertEquals(3000L, result.getTotalAmount());
        assertEquals(1, result.getItems().size());
        assertEquals(3000L, result.getItems().get(0).getLineTotal());
        verify(repository).decreaseStock(product.getId(), 3);
    }

    @Test
    void checkoutCart_stockTakenConcurrently_error() {
        Product product = createProduct();
        CartItem item = new CartItem(null, product.getId(), 3, 1000L, "EUR");

        when(repository.getProductById(product.getId())).thenReturn(Optional.of(product));
        when(repository.decreaseStock(product.getId(), 3)).thenReturn(0);

        BusinessRuleViolationException exception = assertThrows(
            BusinessRuleViolationException.class,
            () -> service.checkoutCart(List.of(item), UUID.randomUUID())
        );

        assertEquals("The stock of this product demanded is not currently available", exception.getMessage());
    }

    @Test
    void checkoutCart_notEnoughStock_doesNotDecrease() {
        Product product = createProduct();
        CartItem item = new CartItem(null, product.getId(), 11, 1000L, "EUR");

        when(repository.getProductById(product.getId())).thenReturn(Optional.of(product));

        assertThrows(BusinessRuleViolationException.class,
            () -> service.checkoutCart(List.of(item), UUID.randomUUID()));

        verify(repository, never()).decreaseStock(any(), any());
    }
}
