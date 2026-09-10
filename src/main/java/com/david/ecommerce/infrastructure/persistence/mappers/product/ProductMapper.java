package com.david.ecommerce.infrastructure.persistence.mappers.product;

import com.david.ecommerce.domain.model.product.Product;
import com.david.ecommerce.infrastructure.controller.product.request.ProductRequest;
import com.david.ecommerce.infrastructure.controller.product.response.ProductResponse;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.product.ProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    List<Product> toDomain(List<ProductEntity> entities);

    Product toDomain(ProductEntity entity);
    Product toDomain(ProductRequest request);

    ProductResponse toResponse(Product product);

    List<ProductResponse> toResponse(List<Product> products);

    @Mapping(source = "categoryId", target = "category.id")
    ProductEntity  toEntity(Product product);

}
