package com.zooapp.shared.infrastructure.web;

import org.springframework.core.MethodParameter;
import org.springframework.core.io.Resource;
import org.springframework.http.ProblemDetail;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/**
 * Wraps successful response bodies of this application's controllers in an {@link ApiResponse}.
 * Scoped to {@code com.zooapp} so framework endpoints (Actuator, Swagger) are untouched; binary,
 * {@link Resource}, {@link ProblemDetail} and already-wrapped bodies pass through.
 */
@RestControllerAdvice(basePackages = "com.zooapp")
public class ResponseEnvelopeAdvice implements ResponseBodyAdvice<Object> {

    private final JsonMapper jsonMapper;

    public ResponseEnvelopeAdvice(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        // Already wrapped (e.g. built by GlobalExceptionHandler) or not a JSON object payload.
        if (body instanceof ApiResponse<?>
                || body instanceof ProblemDetail
                || body instanceof byte[]
                || body instanceof Resource) {
            return body;
        }
        int status = response instanceof ServletServerHttpResponse servlet
                ? servlet.getServletResponse().getStatus()
                : 200;
        ApiResponse<Object> wrapped = new ApiResponse<>(status >= 200 && status < 300, status, body);
        if (body instanceof String) {
            // StringHttpMessageConverter can't write an object, so serialize to JSON ourselves.
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            try {
                return jsonMapper.writeValueAsString(wrapped);
            } catch (JacksonException e) {
                throw new IllegalStateException("Failed to serialize response", e);
            }
        }
        return wrapped;
    }
}
