package com.david.ecommerce.infrastructure.persistence.jpa.repository.users;

import com.david.ecommerce.infrastructure.persistence.jpa.entity.users.UsersEntity;
import com.david.ecommerce.infrastructure.persistence.security.AuthenticatedUser;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UsersJpaRepository extends JpaRepository<UsersEntity, UUID> {
    String UPDATE_PROFILE = """
        UPDATE users
        SET email = COALESCE(CAST(:email AS varchar), email),
            first_name = COALESCE(CAST(:firstName AS varchar), first_name),
            last_name = COALESCE(CAST(:lastName AS varchar), last_name)
        WHERE id = :id
        """;

    String UPDATE_USER = """
        UPDATE users
        SET email = COALESCE(CAST(:email AS varchar), email),
            first_name = COALESCE(CAST(:firstName AS varchar), first_name),
            last_name = COALESCE(CAST(:lastName AS varchar), last_name),
            role = COALESCE(CAST(:role AS varchar), role)
        WHERE id = :id
        """;

    Optional<UsersEntity> findByEmail(String email);

    @Query("""
        SELECT new com.david.ecommerce.infrastructure.persistence.security.AuthenticatedUser(u.id, u.email, u.role)
        FROM UsersEntity u
        WHERE u.id = :id
          AND u.active = true
        """)
    Optional<AuthenticatedUser> findAuthenticatedUserById(@Param("id") UUID id);

    Optional<UsersEntity> findById(UUID id);

    @Modifying
    @Transactional
    @Query("UPDATE UsersEntity u SET u.active = false WHERE u.id = :id")
    int deactivate(@Param("id") UUID id);

    @Modifying
    @Transactional
    @Query(value = UPDATE_PROFILE, nativeQuery = true)
    int updateProfile(@Param("id") UUID id, @Param("email") String email,
                      @Param("firstName") String firstName, @Param("lastName") String lastName);

    @Modifying
    @Transactional
    @Query(value = UPDATE_USER, nativeQuery = true)
    int update(@Param("id") UUID id, @Param("email") String email,
               @Param("firstName") String firstName, @Param("lastName") String lastName,
               @Param("role") String role);
}
