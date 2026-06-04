package com.david.ecommerce.infrastructure.persistence.jpa.repository.cart;

import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.cart.CartItemEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface CartItemJpaRepository extends JpaRepository<CartItemEntity, UUID> {
    String CREATE_ITEM = """
        INSERT INTO cart_items VALUES (:id, :cartId, :productId, :quantity, :unitPrice)
        """;
    String FIND_ITEMS = """
         select id, cart_id as cartId, product_id as productId, quantity, unit_price as unitPrice from cart_items
        """;
    String UPDATE_ITEM = """
        Update cart_items set quantity = :quantity, unit_price = :unitPrice
        where  id = :id
        """;

    @Query(value = CREATE_ITEM, nativeQuery = true)
    @Modifying
    @Transactional
    int createItem(@Param("id") UUID id, @Param("cartId") UUID cartId, @Param("productId") UUID productId,
                   @Param("quantity") Integer quantity, @Param("unitPrice") BigDecimal unitPrice);

    @Query(name = "CartItem.findItems", nativeQuery = true)
    List<CartItem> findItems();

    @Query(value = UPDATE_ITEM, nativeQuery = true)
    @Modifying
    @Transactional
    int updateItem(@Param("id") UUID id,
                   @Param("quantity") Integer quantity,
                   @Param("unitPrice") BigDecimal unitPrice);


}
