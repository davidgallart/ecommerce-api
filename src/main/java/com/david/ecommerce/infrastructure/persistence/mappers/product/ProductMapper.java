package com.david.ecommerce.infrastructure.persistence.mappers.product;

import com.david.ecommerce.domain.model.money.Money;
import com.david.ecommerce.domain.model.product.Product;
import com.david.ecommerce.infrastructure.controller.product.request.ProductRequest;
import com.david.ecommerce.infrastructure.controller.product.request.UpdateProductRequest;
import com.david.ecommerce.infrastructure.controller.product.response.ProductResponse;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.product.ProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", imports = Money.class)
public interface ProductMapper {
    @Mapping(source = "category.id", target = "categoryId")
    Product toDomain(ProductEntity entity);

    @Mapping(target = "price", expression = "java(Money.toMinorUnits(request.getPrice(), request.getCurrency()))")
    Product toDomain(ProductRequest request);

    @Mapping(target = "price", expression = "java(Money.toMinorUnits(request.getPrice(), request.getCurrency()))")
    Product toDomain(UpdateProductRequest request);

    @Mapping(target = "price", expression = "java(Money.toMajorUnits(product.getPrice(), product.getCurrency()))")
    ProductResponse toResponse(Product product);

    List<ProductResponse> toResponse(List<Product> products);

    @Mapping(source = "categoryId", target = "category.id")
    ProductEntity toEntity(Product product);

}
