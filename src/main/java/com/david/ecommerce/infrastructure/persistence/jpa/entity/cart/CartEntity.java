package com.david.ecommerce.infrastructure.persistence.jpa.entity.cart;

import com.david.ecommerce.domain.model.cart.Cart;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.users.UsersEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.david.ecommerce.infrastructure.persistence.jpa.repository.cart.CartJpaRepository.FIND_CARTS;
import static com.david.ecommerce.infrastructure.persistence.jpa.repository.cart.CartJpaRepository.FIND_CART_BY_USER;


@NamedNativeQuery(name = "Carts.findCarts",
    query = FIND_CARTS,
    resultSetMapping = "Mapping.Cart")

@NamedNativeQuery(name = "Carts.findCartByUserId",
    query = FIND_CART_BY_USER,
    resultSetMapping = "Mapping.Cart")

@SqlResultSetMapping(
    name = "Mapping.Cart",
    classes = @ConstructorResult(
        targetClass = Cart.class,
        columns = {
            @ColumnResult(name = "id", type = UUID.class),
            @ColumnResult(name = "userId", type = UUID.class),
            @ColumnResult(name = "createdAt", type = Instant.class),
            @ColumnResult(name = "updatedAt", type = Instant.class)

        }
    )
)
@Entity
@Table(name = "carts")
@Getter
@Setter
public class CartEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UsersEntity user;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItemEntity> items = new ArrayList<>();

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
}
