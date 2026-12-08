package com.zooapp.shared.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Binds the {@code app.security.*} properties. */
@ConfigurationProperties(prefix = "app.security")
public record SecurityProperties(String apiKeyHeader, String apiKey) {
}
