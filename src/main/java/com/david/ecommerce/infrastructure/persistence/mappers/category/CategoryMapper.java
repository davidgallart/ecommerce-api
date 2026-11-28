package com.david.ecommerce.infrastructure.persistence.mappers.category;

import com.david.ecommerce.domain.model.category.Category;
import com.david.ecommerce.infrastructure.controller.category.request.CategoryRequest;
import com.david.ecommerce.infrastructure.controller.category.response.CategoryResponse;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.category.CategoryEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    List<Category> toDomain(List<CategoryEntity> entities);

    Category toDomain(CategoryEntity entity);

    CategoryEntity toEntity(Category category);

    Category toDomain(CategoryRequest category);

    CategoryResponse toResponse(Category category);

    List<CategoryResponse> toResponse(List<Category> categories);


}
