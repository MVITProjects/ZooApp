package com.zooapp.shared.infrastructure.security;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Binds the {@code app.security.*} properties. Startup fails if the API key or header is missing or blank.
 * {@code h2ConsoleEnabled} is optional and defaults to {@code false}; only the {@code local} profile turns it on.
 */
@Validated
@ConfigurationProperties(prefix = "app.security")
public record SecurityProperties(@NotBlank String apiKeyHeader, @NotBlank String apiKey, boolean h2ConsoleEnabled) {
}
