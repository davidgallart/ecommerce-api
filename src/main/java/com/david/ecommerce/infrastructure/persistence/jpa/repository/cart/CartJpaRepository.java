package com.david.ecommerce.infrastructure.persistence.jpa.repository.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.cart.CartEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CartJpaRepository extends JpaRepository<CartEntity, UUID> {
    String CREATE_CART = """
        INSERT INTO carts (id, user_id, created_at) VALUES (:id, :userId, :createdAt)
        """;
    String FIND_CARTS = """
         select id, user_id as userId, created_at as createdAt, updated_at as updatedAt
         from carts order by id
        """;

    Optional<CartEntity> findByUserId(UUID userId);

    @Query(value = CREATE_CART, nativeQuery = true)
    @Modifying
    @Transactional
    void createCart(@Param("id") UUID id, @Param("userId") UUID userId, @Param("createdAt") Instant createdAt);

    @Query(name = "Carts.findCarts", nativeQuery = true)
    List<Cart> findCarts();
}
