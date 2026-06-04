package com.david.ecommerce.infrastructure.persistence.jpa.repository.users;

import com.david.ecommerce.infrastructure.persistence.jpa.entity.users.UsersEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UsersJpaRepository extends JpaRepository<UsersEntity, UUID> {
    String UPDATE_USER = """
         UPDATE users
        SET email = :email,
          first_name = :firstName,
         last_name = :lastName,
         role = :role
         WHERE id = :id
        """;

    Optional<UsersEntity> findByEmail(String email);

    Optional<UsersEntity> findById(UUID id);

    @Modifying
    @Transactional
    @Query(value = UPDATE_USER, nativeQuery = true)
    int update(@Param("id") UUID id, @Param("email") String email,
               @Param("firstName") String firstName, @Param("lastName") String lastName);

}
