package com.david.ecommerce.infrastructure.persistence.product;

import com.david.ecommerce.domain.model.product.Product;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.product.ProductEntity;
import com.david.ecommerce.infrastructure.persistence.jpa.repository.product.ProductJpaRepository;
import com.david.ecommerce.infrastructure.persistence.mappers.product.ProductMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductRepositoryImplTest {

    @Mock
    private ProductJpaRepository jpaRepository;

    @Mock
    private ProductMapper mapper;

    @InjectMocks
    private ProductRepositoryImpl repository;

    @Test
    void getAllProducts_ok() {
        List<ProductEntity> entities = List.of(new ProductEntity());
        List<Product> products = List.of(new Product());

        when(jpaRepository.findAll()).thenReturn(entities);
        when(mapper.toDomain(entities)).thenReturn(products);

        List<Product> result = repository.getAllProducts();

        assertEquals(products, result);

        verify(jpaRepository).findAll();
        verify(mapper).toDomain(entities);
    }

    @Test
    void getProductsOrderBy_desc_ok() {
        List<ProductEntity> entities = List.of(new ProductEntity());
        List<Product> products = List.of(new Product());

        when(jpaRepository.findAll(any(Sort.class))).thenReturn(entities);
        when(mapper.toDomain(entities)).thenReturn(products);

        List<Product> result =
            repository.getProductsOrderBy("name", "desc");

        assertEquals(products, result);

        verify(jpaRepository).findAll(any(Sort.class));
        verify(mapper).toDomain(entities);
    }

    @Test
    void getProductsOrderBy_asc_ok() {
        List<ProductEntity> entities = List.of(new ProductEntity());
        List<Product> products = List.of(new Product());

        when(jpaRepository.findAll(any(Sort.class))).thenReturn(entities);
        when(mapper.toDomain(entities)).thenReturn(products);

        List<Product> result =
            repository.getProductsOrderBy("name", "asc");

        assertEquals(products, result);

        verify(jpaRepository).findAll(any(Sort.class));
        verify(mapper).toDomain(entities);
    }

    @Test
    void getProductById_ok() {
        UUID id = UUID.randomUUID();

        ProductEntity entity = new ProductEntity();
        Product product = new Product();

        when(jpaRepository.findById(id))
            .thenReturn(Optional.of(entity));

        when(mapper.toDomain(entity))
            .thenReturn(product);

        Optional<Product> result = repository.getProductById(id);

        assertTrue(result.isPresent());
        assertEquals(product, result.get());

        verify(jpaRepository).findById(id);
        verify(mapper).toDomain(entity);
    }

    @Test
    void getProductById_empty() {
        UUID id = UUID.randomUUID();

        when(jpaRepository.findById(id))
            .thenReturn(Optional.empty());

        Optional<Product> result = repository.getProductById(id);

        assertTrue(result.isEmpty());

        verify(jpaRepository).findById(id);
    }

    @Test
    void getProductBySlug_ok() {
        ProductEntity entity = new ProductEntity();
        Product product = new Product();

        when(jpaRepository.findBySlug("producto"))
            .thenReturn(Optional.of(entity));

        when(mapper.toDomain(entity))
            .thenReturn(product);

        Optional<Product> result =
            repository.getProductBySlug("producto");

        assertTrue(result.isPresent());
        assertEquals(product, result.get());

        verify(jpaRepository).findBySlug("producto");
        verify(mapper).toDomain(entity);
    }

    @Test
    void getProductBySlug_empty() {
        when(jpaRepository.findBySlug("producto"))
            .thenReturn(Optional.empty());

        Optional<Product> result =
            repository.getProductBySlug("producto");

        assertTrue(result.isEmpty());

        verify(jpaRepository).findBySlug("producto");
    }

    @Test
    void save_ok() {
        Product product = new Product();

        ProductEntity entity = new ProductEntity();

        when(mapper.toEntity(product))
            .thenReturn(entity);

        when(jpaRepository.save(entity))
            .thenReturn(entity);

        when(mapper.toDomain(entity))
            .thenReturn(product);

        Product result = repository.save(product);

        assertEquals(product, result);
        assertNotNull(entity.getId());
        assertNotNull(entity.getCreatedAt());

        verify(mapper).toEntity(product);
        verify(jpaRepository).save(entity);
        verify(mapper).toDomain(entity);
    }

    @Test
    void update_ok() {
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

        when(jpaRepository.update(
            eq(id),
            eq(product.getName()),
            eq(product.getSlug()),
            eq(product.getDescription()),
            eq(product.getPrice()),
            eq(product.getCurrency()),
            eq(product.getStock()),
            eq(product.getSku()),
            eq(product.getCategoryId()),
            any(Instant.class),
            eq(product.getActive())
        )).thenReturn(1);

        int result = repository.update(id, product);

        assertEquals(1, result);

        verify(jpaRepository).update(
            eq(id),
            eq(product.getName()),
            eq(product.getSlug()),
            eq(product.getDescription()),
            eq(product.getPrice()),
            eq(product.getCurrency()),
            eq(product.getStock()),
            eq(product.getSku()),
            eq(product.getCategoryId()),
            any(Instant.class),
            eq(product.getActive())
        );
    }
    @Test
    void changeStatus_ok() {
        UUID id = UUID.randomUUID();

        when(jpaRepository.changeState(id, false))
            .thenReturn(1);

        int result = repository.changeStatus(id, false);

        assertEquals(1, result);

        verify(jpaRepository).changeState(id, false);
    }

    @Test
    void search_conTermYCategoryId_ok() {
        String term = "iPhone";
        Integer categoryId = 3;
        Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "name"));

        ProductEntity entity = new ProductEntity();
        Product product = new Product();
        Page<ProductEntity> entityPage = new PageImpl<>(List.of(entity), pageable, 1);

        when(jpaRepository.searchProducts("%iPhone%", categoryId, pageable))
            .thenReturn(entityPage);
        when(mapper.toDomain(entity))
            .thenReturn(product);

        Page<Product> result = repository.search(term, categoryId, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(product, result.getContent().get(0));

        verify(jpaRepository).searchProducts("%iPhone%", categoryId, pageable);
        verify(mapper).toDomain(entity);
    }

    @Test
    void search_sinTerm_sinCategoria_ok() {
        Pageable pageable = PageRequest.of(0, 20);

        ProductEntity entity = new ProductEntity();
        Product product = new Product();
        Page<ProductEntity> entityPage = new PageImpl<>(List.of(entity), pageable, 1);

        when(jpaRepository.searchProducts("%", null, pageable))
            .thenReturn(entityPage);
        when(mapper.toDomain(entity))
            .thenReturn(product);

        Page<Product> result = repository.search(null, null, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(product, result.getContent().get(0));

        verify(jpaRepository).searchProducts("%", null, pageable);
        verify(mapper).toDomain(entity);
    }

    @Test
    void search_soloCategoryId_ok() {
        Integer categoryId = 5;
        Pageable pageable = PageRequest.of(1, 10);

        Page<ProductEntity> entityPage = new PageImpl<>(List.of(), pageable, 0);

        when(jpaRepository.searchProducts("%", categoryId, pageable))
            .thenReturn(entityPage);

        Page<Product> result = repository.search(null, categoryId, pageable);

        assertEquals(0, result.getTotalElements());
        assertTrue(result.getContent().isEmpty());

        verify(jpaRepository).searchProducts("%", categoryId, pageable);
    }

    @Test
    void search_sortCreatedAt_seTraduceAColumna() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt"));
        Pageable expected = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "created_at"));

        when(jpaRepository.searchProducts("%", null, expected))
            .thenReturn(new PageImpl<>(List.of(), expected, 0));

        repository.search(null, null, pageable);

        verify(jpaRepository).searchProducts("%", null, expected);
    }
}
