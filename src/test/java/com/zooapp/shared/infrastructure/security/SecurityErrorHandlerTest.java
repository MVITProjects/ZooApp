package com.zooapp.shared.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import tools.jackson.databind.json.JsonMapper;

class SecurityErrorHandlerTest {

    private final SecurityErrorHandler handler =
            new SecurityErrorHandler(JsonMapper.builder().build());

    @Test
    void commenceWrites401ProblemDetail() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/secure");
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.commence(request, response, new BadCredentialsException("x"));

        assertEquals(401, response.getStatus());
        assertTrue(response.getContentType().startsWith("application/problem+json"));
        assertTrue(response.getContentAsString().contains("\"detail\":\"Authentication required\""));
        assertTrue(response.getContentAsString().contains("\"instance\":\"/secure\""));
    }

    @Test
    void handleWrites403ProblemDetail() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("DELETE", "/admin");
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.handle(request, response, new AccessDeniedException("x"));

        assertEquals(403, response.getStatus());
        assertTrue(response.getContentAsString().contains("\"detail\":\"Access denied\""));
    }
}
