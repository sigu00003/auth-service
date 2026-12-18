package de.abatultra.authservice.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures OpenAPI / Swagger UI metadata, Traefik server prefix,
 * Bearer JWT security scheme, and the RFC 9457 ProblemDetail error schema.
 */

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("Auth Service API")
                        .version("v1")
                        .description("""
                                Authentication & JWT service for the ship cluster

                                **Developers:**
                                * Keanou Dupper (kdupper@htwsaar.de)
                                * Sinthujan Gunanesan (sigu00003@htwsaar.de)
                                """)
                        .contact(new Contact()
                                .name("Development Team Ship")
                                .email("htw-saar@htwsaar.de")))
                .addServersItem(new Server()
                        .url("/auth")
                        .description("Cluster (via Traefik)"))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                                .name(securitySchemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }

    @Bean
    public OpenApiCustomizer problemDetailSchema() {
        return openApi -> {
            if (openApi.getComponents() != null) {
                openApi.getComponents().addSchemas("ProblemDetail", new ObjectSchema()
                        .description("Error response formatted as RFC 9457 Problem Detail")
                        .addProperty("type", new StringSchema().format("uri-reference")._default("about:blank")
                                .description("URI reference identifying the problem type (omitted when about:blank)"))
                        .addProperty("title", new StringSchema().example("Unauthorized")
                                .description("Short, human-readable summary of the HTTP status"))
                        .addProperty("status", new IntegerSchema().example(401)
                                .description("HTTP status code"))
                        .addProperty("detail", new StringSchema().example("Invalid or missing token")
                                .description("Human-readable explanation specific to this error"))
                        .addProperty("instance", new StringSchema().format("uri-reference").example("/api/v1/auth/me")
                                .description("Path of the request that failed")));
            }
        };
    }
}