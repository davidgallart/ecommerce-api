package com.david.ecommerce.infrastructure.persistence.jpa.repository.address;

import com.david.ecommerce.domain.model.address.Address;
import com.david.ecommerce.infrastructure.persistence.jpa.entity.address.AddressEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AddressJpaRepository extends JpaRepository<AddressEntity, UUID> {
    String CREATE_ADDRESS = """
        INSERT INTO addresses (
            id,
            user_id,
            full_name,
            street,
            city,
            postal_code,
            country,
            phone,
            is_default
        ) VALUES (
            :id,
            :userId,
            :fullName,
            :street,
            :city,
            :postalCode,
            :country,
            :phone,
            :isDefault
        );
        """;
    String UPDATE_ADDRESS = """
        UPDATE addresses SET
            full_name = :fullName,
            street = :street,
            city = :city,
            postal_code = :postalCode,
            country = :country,
            phone = :phone,
            is_default = :isDefault
        WHERE id = :addressId
          AND user_id = :userId
        """;
    String DELETE_ADDRESS = """
        DELETE FROM addresses
        WHERE id = :addressId
          AND user_id = :userId
        """;

    List<AddressEntity> findByUserId(UUID userId);

    Optional<AddressEntity> findByIdAndUserId(UUID id, UUID userId);

    @Query(value = CREATE_ADDRESS, nativeQuery = true)
    @Modifying
    @Transactional
    int createAddress(@Param("id") UUID id,@Param("userId") UUID userId,
                      @Param("fullName") String fullName, @Param("street") String street,
                      @Param("city") String city, @Param("postalCode") String postalCode,
                      @Param("country") String country, @Param("phone") String phone,
                      @Param("isDefault") boolean isDefault);

    @Query(value = UPDATE_ADDRESS, nativeQuery = true)
    @Modifying
    @Transactional
    int updateAddress(@Param("addressId") UUID addressId, @Param("userId") UUID userId,
                      @Param("fullName") String fullName, @Param("street") String street,
                      @Param("city") String city, @Param("postalCode") String postalCode,
                      @Param("country") String country, @Param("phone") String phone,
                      @Param("isDefault") boolean isDefault);

    @Modifying
    @Query(value = DELETE_ADDRESS, nativeQuery = true)
    int deleteAddress(@Param("addressId") UUID addressId,
                      @Param("userId") UUID userId);


}
