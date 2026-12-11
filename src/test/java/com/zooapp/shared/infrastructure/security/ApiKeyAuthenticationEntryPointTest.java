package com.zooapp.shared.infrastructure.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.zooapp.shared.infrastructure.web.CorrelationIdFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(ApiKeyAuthenticationEntryPointTest.Probe.class)
@EnableWebSecurity
@Import({ApiKeyAuthenticationEntryPointTest.Probe.class, SecurityConfig.class, CorrelationIdFilter.class})
class ApiKeyAuthenticationEntryPointTest {

    @RestController
    static class Probe {
        @GetMapping("/api/v1/anything")
        String ok() {
            return "ok";
        }
    }

    @Autowired MockMvc mvc;

    @Test
    void unauthorizedBodyCarriesCorrelationId() throws Exception {
        mvc.perform(get("/api/v1/anything").header("X-Correlation-ID", "req-42"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("X-Correlation-ID", "req-42"))
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.correlationId").value("req-42"));
    }

    @Test
    void unauthorizedWithoutSuppliedIdGetsGeneratedOne() throws Exception {
        String id = mvc.perform(get("/api/v1/anything"))
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getHeader("X-Correlation-ID");
        mvc.perform(get("/api/v1/anything").header("X-Correlation-ID", id))
                .andExpect(jsonPath("$.correlationId").value(id));
    }
}
