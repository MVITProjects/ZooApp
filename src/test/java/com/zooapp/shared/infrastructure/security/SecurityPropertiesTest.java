package com.zooapp.shared.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.PropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.FileSystemResource;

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
                });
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

    /** Uses the real main application.yml, which the test application.yml shadows on the classpath. */
    @Test
    void mainConfigFailsWhenApiKeyVariableIsUnset() {
        runner.withInitializer(ctx -> {
                    var sources = ctx.getEnvironment().getPropertySources();
                    // Ignore an API_KEY exported in the shell or CI running this test.
                    sources.remove(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
                    mainApplicationYml().forEach(sources::addLast);
                })
                .run(ctx -> assertThat(ctx).hasFailed().getFailure().hasStackTraceContaining("apiKey"));
    }

    private static List<PropertySource<?>> mainApplicationYml() {
        try {
            return new YamlPropertySourceLoader()
                    .load("main", new FileSystemResource("src/main/resources/application.yml"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Configuration
    @EnableConfigurationProperties(SecurityProperties.class)
    static class TestConfig {
    }
}
