package com.david.ecommerce.infrastructure.persistence.jpa.entity.product;

import com.david.ecommerce.domain.model.product.Product;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.category.CategoryEntity;
import jakarta.persistence.Column;
import jakarta.persistence.ColumnResult;
import jakarta.persistence.ConstructorResult;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SqlResultSetMapping;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@SqlResultSetMapping(
    name = "Mapping.Product",
    classes = @ConstructorResult(
        targetClass = Product.class,
        columns = {
            @ColumnResult(name = "id", type = UUID.class),
            @ColumnResult(name = "name", type = String.class),
            @ColumnResult(name = "slug", type = String.class),
            @ColumnResult(name = "description", type = String.class),
            @ColumnResult(name = "price", type = Long.class),
            @ColumnResult(name = "currency", type = String.class),
            @ColumnResult(name = "stock", type = Integer.class),
            @ColumnResult(name = "sku", type = String.class),
            @ColumnResult(name = "active", type = Boolean.class),
            @ColumnResult(name = "categoryId", type = Integer.class),
            @ColumnResult(name = "createdAt", type = Instant.class),
            @ColumnResult(name = "updatedAt", type = Instant.class)
        }
    )
)
@Entity
@Table(name = "products")
@Getter
@Setter
public class ProductEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    private String description;

    @Column(nullable = false)
    private Long price;

    @Column(nullable = false)
    private String currency;

    @Column(nullable = false)
    private Integer stock;

    @Column(nullable = false, unique = true)
    private String sku;

    @Column(nullable = false)
    private Boolean active;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private CategoryEntity category;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;
}
