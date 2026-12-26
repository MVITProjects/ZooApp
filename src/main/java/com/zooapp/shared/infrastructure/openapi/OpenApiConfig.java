package com.zooapp.shared.infrastructure.openapi;

import com.zooapp.shared.infrastructure.security.SecurityProperties;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Describes the API and declares the API-key scheme globally so Swagger UI's "Authorize" button
 * sends the same header that {@code ApiKeyFilter} checks.
 */
@Configuration
@RequiredArgsConstructor
public class OpenApiConfig {

    static final String API_KEY_SCHEME = "apiKey";

    private final SecurityProperties securityProperties;

    @Bean
    OpenAPI openApi(@Value("${spring.application.name:API}") String applicationName) {
        return new OpenAPI()
                .info(new Info().title(applicationName + " API").version("v1"))
                .components(new Components()
                        .addSecuritySchemes(
                                API_KEY_SCHEME,
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)
                                        .name(securityProperties.apiKeyHeader())))
                .addSecurityItem(new SecurityRequirement().addList(API_KEY_SCHEME));
    }
}
