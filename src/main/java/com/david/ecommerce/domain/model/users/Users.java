package com.david.ecommerce.domain.model.users;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Users {
    private UUID id;
    private String email;
    private String passwordHash;
    private Role role;
    private String firstName;
    private String lastName;
    private Instant createdAt;
    private Boolean active;
}
