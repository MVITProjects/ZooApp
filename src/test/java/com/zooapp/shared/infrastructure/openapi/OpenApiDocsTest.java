package com.zooapp.shared.infrastructure.openapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.zooapp.support.PostgresContainerConfig;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

class OpenApiDocsTest {

    @SpringBootTest(properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
    @Import(PostgresContainerConfig.class)
    @AutoConfigureMockMvc
    @Nested
    class Enabled {

        @Autowired
        MockMvc mvc;

        @Test
        void specIsPublicAndDeclaresApiKeyScheme() throws Exception {
            mvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andExpect(
                            jsonPath("$.components.securitySchemes.apiKey.type").value("apiKey"))
                    .andExpect(
                            jsonPath("$.components.securitySchemes.apiKey.in").value("header"))
                    .andExpect(
                            jsonPath("$.components.securitySchemes.apiKey.name").value("X-API-KEY"));
        }
    }

    @SpringBootTest
    @Import(PostgresContainerConfig.class)
    @AutoConfigureMockMvc
    @Nested
    class DisabledByDefault {

        @Autowired
        MockMvc mvc;

        @Test
        void specIsNotServed() throws Exception {
            mvc.perform(get("/v3/api-docs")).andExpect(status().isUnauthorized());
        }
    }
}
