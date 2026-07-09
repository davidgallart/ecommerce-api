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
import java.util.Optional;
import java.util.UUID;

public interface CartItemJpaRepository extends JpaRepository<CartItemEntity, UUID> {
    String CREATE_ITEM = """
        INSERT INTO cart_items
        SELECT
            :cartId,
            p.id,
            :quantity,
            :unitPrice
        FROM products p
        WHERE p.id = :productId
          AND p.stock >= :quantity
        ON CONFLICT (cart_id, product_id)
        DO UPDATE SET
            quantity = cart_items.quantity + EXCLUDED.quantity,
            unit_price = EXCLUDED.unit_price
        WHERE (
            cart_items.quantity + EXCLUDED.quantity
        ) <= (
            SELECT stock
            FROM products
            WHERE id = EXCLUDED.product_id
        );
        """;
    String FIND_ITEMS = """
         select cart_id as cartId, product_id as productId, quantity, p.price as unitPrice from cart_items ci
         left join products p on  p.id = ci.product_id
         where cart_id = :cartId
        """;
    String FIND_ALL_ITEMS = """
         select cart_id as cartId, product_id as productId, quantity, unit_price as unitPrice from cart_items
        """;
    String FIND_ITEM_BY_PRODUCT_ID = """
        select cart_id as cartId, product_id as productId, quantity, unit_price as unitPrice from cart_items
        where product_id = :productId and cart_id = :cartId
        """;
    String UPDATE_ITEM = """
        Update cart_items set quantity = :quantity, unit_price = :unitPrice
        where cart_id = :cartId and  product_id = :productId
        """;
    String DELETE_ITEM = """
         DELETE FROM cart_items where cart_id = :cartId and product_id = :productId;
        """;
    String CLEAN_CART = """
         DELETE FROM cart_items where cart_id = :cartId;
        """;

    @Query(value = CREATE_ITEM, nativeQuery = true)
    @Modifying
    @Transactional
    int createItem(@Param("cartId") UUID cartId, @Param("productId") UUID productId,
                   @Param("quantity") Integer quantity, @Param("unitPrice") BigDecimal unitPrice);

    @Query(name = "CartItem.findAllItems", nativeQuery = true)
    List<CartItem> findItems();

    @Query(name = "CartItem.findItems", nativeQuery = true)
    List<CartItem> findItemsByCartId(@Param("cartId") UUID cartId);


    @Query(name = "CartItem.findItemByIds", nativeQuery = true)
    Optional<CartItem> findItemByIds(@Param("cartId") UUID cartId, @Param("productId") UUID productId);

    @Query(value = UPDATE_ITEM, nativeQuery = true)
    @Modifying
    @Transactional
    void updateItem(@Param("cartId") UUID cartId,
                   @Param("productId") UUID productId,
                   @Param("quantity") Integer quantity,
                   @Param("unitPrice") BigDecimal unitPrice);

    @Query(value = DELETE_ITEM, nativeQuery = true)
    @Modifying
    @Transactional
    void deleteItem(@Param("cartId") UUID cartId,
                   @Param("productId") UUID productId);

    @Query(value = CLEAN_CART, nativeQuery = true)
    @Modifying
    @Transactional
    void cleanCart(@Param("cartId") UUID cartId);


}
