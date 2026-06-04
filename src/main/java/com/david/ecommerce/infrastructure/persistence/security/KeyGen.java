package com.david.ecommerce.infrastructure.persistence.security;

import io.jsonwebtoken.security.Keys;
import java.util.Base64;

public class KeyGen {
    public static void main(String[] args) {
        String key = Base64.getEncoder()
            .encodeToString(Keys.secretKeyFor(io.jsonwebtoken.SignatureAlgorithm.HS256).getEncoded());
        System.out.println(key);
    }
}