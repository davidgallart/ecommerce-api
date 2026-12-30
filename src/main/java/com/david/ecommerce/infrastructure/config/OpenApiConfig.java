package com.david.ecommerce.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI(@Value("${app.registration.enabled:true}") boolean registrationEnabled) {
        String schemeName = "bearerAuth";
        String registration = registrationEnabled
            ? ""
            : "\n\nRegistration is disabled in this deployment: new accounts cannot be created.";

        return new OpenAPI()
            .info(new Info()
                .title("Ecommerce API")
                .version("1.0")
                .description("REST API for an online store: catalog, cart, orders, payments and users. "
                    + "Log in with POST /auth/login and use the access token in Authorize."
                    + registration
                    + "\n\nMade by David Gallart"))
            .tags(List.of(
                tag("Auth", "Log in and renew the tokens"),
                tag("Users", "Profile of the logged-in user and user administration"),
                tag("Products", "Public catalog and product administration"),
                tag("Categories", "Public categories and category administration"),
                tag("Cart", "Cart of the logged-in user"),
                tag("Addresses", "Shipping addresses of the logged-in user"),
                tag("Orders", "Checkout and order tracking"),
                tag("Payments", "Payments and refunds (simulated gateway)")
            ))
            .addSecurityItem(new SecurityRequirement().addList(schemeName))
            .components(new Components().addSecuritySchemes(
                schemeName,
                new SecurityScheme()
                    .name(schemeName)
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
            ));
    }

    private static Tag tag(String name, String description) {
        return new Tag().name(name).description(description);
    }
}
