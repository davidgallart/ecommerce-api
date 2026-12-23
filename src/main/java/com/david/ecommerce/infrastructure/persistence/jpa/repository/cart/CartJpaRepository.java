package com.david.ecommerce.infrastructure.persistence.jpa.repository.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.cart.CartEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface CartJpaRepository extends JpaRepository<CartEntity, UUID> {
    String CREATE_CART = """
        INSERT INTO carts (id, user_id, created_at) VALUES (:id, :userId, :createdAt)
        """;
    String FIND_CARTS = """
         select id, user_id as userId, created_at as createdAt, updated_at as updatedAt
         from carts
        """;
    String COUNT_CARTS = "select count(*) from carts";
    String FIND_CART_BY_USER = """
        Select id, user_id as userId, created_at as createdAt, updated_at as updatedAt
         from carts where user_id = :userId for update
        """;

    @Query(name = "Carts.findCartByUserId", nativeQuery = true)
    Optional<Cart> findByUserId(UUID userId);

    @NativeQuery(value = FIND_CARTS, countQuery = COUNT_CARTS, sqlResultSetMapping = "Mapping.Cart")
    Page<Cart> findCarts(Pageable pageable);

    @Query(value = CREATE_CART, nativeQuery = true)
    @Modifying
    @Transactional
    void createCart(@Param("id") UUID id, @Param("userId") UUID userId, @Param("createdAt") Instant createdAt);

    @Modifying
    @Query("UPDATE CartEntity c SET c.updatedAt = :updatedAt WHERE c.id = :cartId")
    void touch(UUID cartId, Instant updatedAt);
}
