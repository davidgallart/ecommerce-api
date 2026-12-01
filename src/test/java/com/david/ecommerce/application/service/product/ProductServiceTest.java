package com.david.ecommerce.application.service.product;

import com.david.ecommerce.domain.exceptions.NotFoundException;
import com.david.ecommerce.application.service.order.OrderTotalItems;
import com.david.ecommerce.domain.exceptions.BusinessRuleViolationException;
import com.david.ecommerce.domain.exceptions.InvalidInputException;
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
    void getAllProducts_ok() {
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
            1000L,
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
    void getProductsOrderBy_upperCaseDirection_ok() {
        when(repository.getProductsOrderBy("createdAt", "DESC")).thenReturn(List.of());

        service.getProductsOrderBy("createdAt", "DESC");

        verify(repository).getProductsOrderBy("createdAt", "DESC");
    }

    @Test
    void getProductsOrderBy_unknownField_invalidInput() {
        InvalidInputException exception = assertThrows(InvalidInputException.class,
            () -> service.getProductsOrderBy("foo", "asc"));

        assertEquals("Invalid sort field 'foo'. Allowed: name, price, stock, createdAt, updatedAt", exception.getMessage());
        verifyNoInteractions(repository);
    }

    @Test
    void getProductsOrderBy_unknownDirection_invalidInput() {
        InvalidInputException exception = assertThrows(InvalidInputException.class,
            () -> service.getProductsOrderBy("name", "xyz"));

        assertEquals("Invalid sort direction 'xyz'. Allowed: asc, desc", exception.getMessage());
        verifyNoInteractions(repository);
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
    void getProductBySlug_ok() {
        String slug = "producto";

        Product product = new Product(
            UUID.randomUUID(),
            "Producto",
            slug,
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
            NotFoundException.class,
            () -> service.changeStatus(id)
        );

        verify(repository).getProductById(id);
        verify(repository, never()).changeStatus(any(), anyBoolean());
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
