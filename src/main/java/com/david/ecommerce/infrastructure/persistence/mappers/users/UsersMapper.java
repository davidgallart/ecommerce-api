package com.david.ecommerce.infrastructure.persistence.mappers.users;

import com.david.ecommerce.domain.model.users.Users;
import com.david.ecommerce.infrastructure.controller.users.request.AdminUpdateUserRequest;
import com.david.ecommerce.infrastructure.controller.users.request.UpdateProfileRequest;
import com.david.ecommerce.infrastructure.controller.users.response.UsersResponse;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.users.UsersEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UsersMapper {
    List<Users> toDomain(List<UsersEntity> entities);

    Users toDomain(UsersEntity entities);

    Users toDomain(UpdateProfileRequest request);

    Users toDomain(AdminUpdateUserRequest request);

    UsersEntity toEntity(Users user);

    UsersResponse toResponse(Users user);

    List<UsersResponse> toResponse(List<Users> users);

}
