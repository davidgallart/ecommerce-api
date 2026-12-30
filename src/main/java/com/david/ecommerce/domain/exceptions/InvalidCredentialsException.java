package com.david.ecommerce.domain.exceptions;

public class InvalidCredentialsException extends DomainException {

    public InvalidCredentialsException() {
        this("Invalid credentials");
    }

    public InvalidCredentialsException(String message) {
        super(message);
    }
}
