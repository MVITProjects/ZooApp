package com.zooapp.shared.infrastructure.security;

import com.zooapp.shared.infrastructure.web.CorrelationIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.slf4j.MDC;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

/** Writes a 401 problem-detail JSON body that includes the correlation ID. */
public class ApiKeyAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        String id = MDC.get(CorrelationIdFilter.MDC_KEY);
        StringBuilder json = new StringBuilder("{\"type\":\"about:blank\",\"title\":\"Unauthorized\",\"status\":401");
        if (id != null) {
            // The ID is validated by CorrelationIdFilter ([A-Za-z0-9_-]) so no JSON escaping is needed.
            json.append(",\"correlationId\":\"").append(id).append('"');
        }
        json.append('}');
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/problem+json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(json.toString());
    }
}
