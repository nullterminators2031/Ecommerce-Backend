package com.ecommerce.api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Central OpenAPI / Swagger configuration.
 *
 * <p>Defines the API metadata and a reusable "bearerAuth" security scheme so that
 * protected endpoints can be exercised straight from the Swagger UI after pasting
 * in a JWT obtained from {@code POST /api/auth/login}.</p>
 *
 * <p>Once the app is running, the documentation is available at:
 * <ul>
 *     <li>Swagger UI:  http://localhost:8080/swagger-ui.html</li>
 *     <li>OpenAPI JSON: http://localhost:8080/v3/api-docs</li>
 * </ul></p>
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI ecommerceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("E-commerce API")
                        .description("REST API for the E-commerce application: authentication, product catalog, "
                                + "shopping cart, and order management. Secured endpoints require a JWT "
                                + "Bearer token obtained from POST /api/auth/login.")
                        .version("v1")
                        .contact(new Contact().name("E-commerce Team"))
                        .license(new License().name("Apache 2.0")))
                // Register the JWT bearer scheme so the "Authorize" button appears in Swagger UI.
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Paste the JWT returned by /api/auth/login (without the 'Bearer ' prefix).")));
    }
}
