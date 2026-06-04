package com.david.ecommerce.infrastructure.controller.users.request;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class UserRequest {
    private String email;
    private String firstName;
    private String lastName;
}
