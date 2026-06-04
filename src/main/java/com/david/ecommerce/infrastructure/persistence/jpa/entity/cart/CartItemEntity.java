package com.david.ecommerce.infrastructure.persistence.jpa.entity.cart;

import com.david.ecommerce.domain.model.cart.CartItem;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.product.ProductEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

import static com.david.ecommerce.infrastructure.persistence.jpa.repository.cart.CartItemJpaRepository.FIND_ITEMS;

@NamedNativeQuery(name = "CartItem.findItems",
    query = FIND_ITEMS,
    resultSetMapping = "Mapping.CartItem")

@SqlResultSetMapping(
    name = "Mapping.CartItem",
    classes = @ConstructorResult(
        targetClass = CartItem.class,
        columns = {
            @ColumnResult(name = "id", type = UUID.class),
            @ColumnResult(name = "cartId", type = UUID.class),
            @ColumnResult(name = "productId", type = UUID.class),
            @ColumnResult(name = "quantity", type = Integer.class),
            @ColumnResult(name = "unitPrice", type = BigDecimal.class)


        }
    )
)

@Entity
@Table(name = "cart_items")
@Getter
@Setter
public class CartItemEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private CartEntity cart;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductEntity product;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false)
    private BigDecimal unitPrice;

}
