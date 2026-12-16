package com.zooapp.shared.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;
import org.springframework.context.annotation.Configuration;

class SecurityPropertiesTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(TestConfig.class);

    @Test
    void bindsWhenAllPropertiesAreSet() {
        runner.withPropertyValues("app.security.api-key-header=X-API-KEY", "app.security.api-key=secret")
                .run(ctx -> {
                    assertThat(ctx).hasNotFailed();
                    SecurityProperties props = ctx.getBean(SecurityProperties.class);
                    assertThat(props.apiKeyHeader()).isEqualTo("X-API-KEY");
                    assertThat(props.apiKey()).isEqualTo("secret");
                    assertThat(props.h2ConsoleEnabled()).isFalse();
                });
    }

    @Test
    void enablesH2ConsoleOnlyWhenExplicitlySet() {
        runner.withPropertyValues("app.security.api-key-header=X-API-KEY", "app.security.api-key=secret",
                        "app.security.h2-console-enabled=true")
                .run(ctx -> assertThat(ctx.getBean(SecurityProperties.class).h2ConsoleEnabled()).isTrue());
    }

    @Test
    void failsWhenApiKeyIsMissing() {
        runner.withPropertyValues("app.security.api-key-header=X-API-KEY")
                .run(ctx -> assertThat(ctx).hasFailed().getFailure().hasStackTraceContaining("apiKey"));
    }

    @Test
    void failsWhenApiKeyIsBlank() {
        runner.withPropertyValues("app.security.api-key-header=X-API-KEY", "app.security.api-key=")
                .run(ctx -> assertThat(ctx).hasFailed().getFailure().hasStackTraceContaining("apiKey"));
    }

    @Configuration
    @EnableConfigurationProperties(SecurityProperties.class)
    static class TestConfig {
    }
}
