package com.zooapp.shared.infrastructure.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.zooapp.shared.infrastructure.correlation.CorrelationIdFilter;
import com.zooapp.shared.infrastructure.security.SecurityConfig;
import com.zooapp.shared.infrastructure.security.SecurityErrorHandler;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exercises the shared web plumbing (security filter, error handler, response envelope, correlation id)
 * through a throwaway controller, so the tests don't depend on any business module.
 */
@EnableWebSecurity
@WebMvcTest(WebInfrastructureTest.ProbeController.class)
@Import({
    WebInfrastructureTest.ProbeController.class,
    SecurityConfig.class,
    SecurityErrorHandler.class,
    RequestLoggingInterceptor.class,
    ResponseLoggingInterceptor.class,
    CorrelationIdFilter.class
})
@TestPropertySource(properties = {"app.security.api-key-header=X-API-KEY", "app.security.api-key=k"})
class WebInfrastructureTest {

    private static final String KEY = "X-API-KEY";

    @Autowired
    MockMvc mvc;

    @RestController
    static class ProbeController {

        record Payload(String name) {}

        record Body(@NotBlank String name) {}

        @GetMapping("/probe/object")
        Payload object() {
            return new Payload("lion");
        }

        @GetMapping("/probe/string")
        String string() {
            return "hello";
        }

        @GetMapping("/probe/wrapped")
        ApiResponse<String> wrapped() {
            return new ApiResponse<>(true, 200, "already");
        }

        @GetMapping("/probe/bytes")
        byte[] bytes() {
            return new byte[] {1, 2, 3};
        }

        @PostMapping("/probe/created")
        @ResponseStatus(HttpStatus.CREATED)
        Payload created() {
            return new Payload("new");
        }

        @PostMapping("/probe/validate")
        Payload validate(@Valid @RequestBody Body body) {
            return new Payload(body.name());
        }

        @GetMapping("/probe/boom")
        Payload boom() {
            throw new IllegalStateException("secret internal detail");
        }
    }

    @Nested
    class ApiKeySecurity {

        @Test
        void missingKeyReturns401ProblemJson() throws Exception {
            mvc.perform(get("/probe/object"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(401))
                    .andExpect(jsonPath("$.detail").value("Authentication required"))
                    .andExpect(jsonPath("$.instance").value("/probe/object"));
        }

        @Test
        void wrongKeyReturns401() throws Exception {
            mvc.perform(get("/probe/object").header(KEY, "nope")).andExpect(status().isUnauthorized());
        }

        @Test
        void validKeyReturns200() throws Exception {
            mvc.perform(get("/probe/object").header(KEY, "k")).andExpect(status().isOk());
        }

        @Test
        void rejectedResponsesStillCarryCorrelationId() throws Exception {
            mvc.perform(get("/probe/object").header(CorrelationIdFilter.HEADER_NAME, "trace-1"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(header().string(CorrelationIdFilter.HEADER_NAME, "trace-1"));
        }
    }

    @Nested
    class ExceptionHandling {

        @Test
        void validationErrorReturns400WithFieldViolations() throws Exception {
            mvc.perform(post("/probe/validate")
                            .header(KEY, "k")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value("Validation failed"))
                    .andExpect(jsonPath("$.violations[0].field").value("name"))
                    .andExpect(jsonPath("$.violations[0].message").isNotEmpty());
        }

        @Test
        void malformedJsonReturns400() throws Exception {
            mvc.perform(post("/probe/validate")
                            .header(KEY, "k")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{not json"))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        }

        @Test
        void unknownRouteReturns404ProblemJson() throws Exception {
            mvc.perform(get("/probe/missing").header(KEY, "k"))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404));
        }

        @Test
        void wrongMethodReturns405() throws Exception {
            mvc.perform(post("/probe/object").header(KEY, "k")).andExpect(status().isMethodNotAllowed());
        }

        @Test
        void unexpectedExceptionReturns500WithoutLeakingDetails() throws Exception {
            mvc.perform(get("/probe/boom").header(KEY, "k"))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value("Unexpected error"))
                    .andExpect(content().string(not(containsString("secret internal detail"))));
        }
    }

    @Nested
    class ResponseEnvelope {

        @Test
        void wrapsObjects() throws Exception {
            mvc.perform(get("/probe/object").header(KEY, "k"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.status").value(200))
                    .andExpect(jsonPath("$.data.name").value("lion"));
        }

        @Test
        void wrapsStringsAsJson() throws Exception {
            mvc.perform(get("/probe/string").header(KEY, "k"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").value("hello"));
        }

        @Test
        void doesNotDoubleWrap() throws Exception {
            mvc.perform(get("/probe/wrapped").header(KEY, "k"))
                    .andExpect(jsonPath("$.data").value("already"))
                    .andExpect(jsonPath("$.data.data").doesNotExist());
        }

        @Test
        void reportsActualStatus() throws Exception {
            mvc.perform(post("/probe/created").header(KEY, "k"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.status").value(201))
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        void leavesByteArraysAlone() throws Exception {
            mvc.perform(get("/probe/bytes").header(KEY, "k").accept(MediaType.APPLICATION_OCTET_STREAM))
                    .andExpect(status().isOk())
                    .andExpect(content().bytes(new byte[] {1, 2, 3}));
        }

        @Test
        void doesNotWrapErrors() throws Exception {
            mvc.perform(get("/probe/boom").header(KEY, "k"))
                    .andExpect(jsonPath("$.success").doesNotExist());
        }
    }
}
