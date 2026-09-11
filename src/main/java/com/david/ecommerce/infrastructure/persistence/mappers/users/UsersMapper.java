package com.david.ecommerce.infrastructure.persistence.mappers.users;

import com.david.ecommerce.domain.model.users.Users;
import com.david.ecommerce.infrastructure.controller.users.request.UserRequest;
import com.david.ecommerce.infrastructure.controller.users.response.UsersResponse;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.users.UsersEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UsersMapper {
    List<Users> toDomain(List<UsersEntity> entities);

    Users toDomain(UsersEntity entities);

    Users toDomain(UserRequest request);
    UsersEntity toEntity(Users user);

    UsersResponse toResponse(Users user);

    List<UsersResponse> toResponse(List<Users> users);

}
