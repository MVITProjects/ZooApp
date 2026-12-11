package com.zooapp.shared.infrastructure.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.zooapp.shared.infrastructure.adapter.in.rest.GlobalExceptionHandler;
import com.zooapp.shared.infrastructure.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


@WebMvcTest(CorrelationIdProblemAdviceTest.Probe.class)
@EnableWebSecurity
@Import({CorrelationIdProblemAdviceTest.Probe.class, SecurityConfig.class, GlobalExceptionHandler.class,
        CorrelationIdFilter.class, CorrelationIdProblemAdvice.class})
class CorrelationIdProblemAdviceTest {

    @RestController
    static class Probe {
        @GetMapping("/probe/problem")
        ProblemDetail problem() {
            throw new IllegalArgumentException("nope");
        }

        @ExceptionHandler(IllegalArgumentException.class)
        ProblemDetail handle(IllegalArgumentException ex) {
            return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        }

        @GetMapping("/probe/ok")
        String ok() {
            return "ok";
        }
    }

    @Autowired MockMvc mvc;

    @Test
    void errorBodyCarriesHeaderId() throws Exception {
        MvcResult r = mvc.perform(get("/probe/problem").header("X-API-KEY", "change-me")
                        .header("X-Correlation-ID", "abc-123"))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("X-Correlation-ID", "abc-123"))
                .andExpect(jsonPath("$.correlationId").value("abc-123"))
                .andReturn();
    }

    @Test
    void generatedIdMatchesHeader() throws Exception {
        String id = mvc.perform(get("/probe/problem").header("X-API-KEY", "change-me"))
                .andExpect(jsonPath("$.correlationId").exists())
                .andReturn().getResponse().getHeader("X-Correlation-ID");
        mvc.perform(get("/probe/problem").header("X-API-KEY", "change-me")
                        .header("X-Correlation-ID", id))
                .andExpect(jsonPath("$.correlationId").value(id));
    }

    @Test
    void successResponseHasHeaderOnly() throws Exception {
        mvc.perform(get("/probe/ok").header("X-API-KEY", "change-me"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Correlation-ID"));
    }
}
