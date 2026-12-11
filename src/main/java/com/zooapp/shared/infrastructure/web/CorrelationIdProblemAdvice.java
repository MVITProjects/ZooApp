package com.zooapp.shared.infrastructure.web;

import org.slf4j.MDC;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/** Adds the current correlation ID to every {@link ProblemDetail} error body. */
@RestControllerAdvice
public class CorrelationIdProblemAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        // Body type is checked in beforeBodyWrite so ResponseEntity<ProblemDetail> is covered too.
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        String id = MDC.get(CorrelationIdFilter.MDC_KEY);
        if (body instanceof ProblemDetail pd && id != null) {
            pd.setProperty("correlationId", id);
        }
        return body;
    }
}
