package com.david.ecommerce.infrastructure.persistence.mappers.address;

import com.david.ecommerce.domain.model.address.Address;
import com.david.ecommerce.infrastructure.controller.address.request.AddressRequest;
import com.david.ecommerce.infrastructure.controller.address.response.AddressResponse;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.address.AddressEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AddressMapper {

    @Mapping(source = "user.id", target = "userId")
    Address toDomain(AddressEntity entity);

    List<Address> toDomain(List<AddressEntity> entities);

    AddressEntity toEntity(Address domain);

    Address toDomain(AddressRequest request);

    AddressResponse toResponse(Address domain);

    List<AddressResponse> toResponse(List<Address> domain);


}
