package com.zooapp.shared.infrastructure.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** Post-request interceptor: logs the outcome (status, duration) once the request completes. */
@Slf4j
@Component
public class ResponseLoggingInterceptor implements HandlerInterceptor {

    @Override
    public void afterCompletion(
            HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        Object start = request.getAttribute(RequestLoggingInterceptor.START_TIME_ATTR);
        long ms = start instanceof Long s ? (System.nanoTime() - s) / 1_000_000 : -1;
        if (ex != null) {
            log.error(
                    "Request failed: {} {} -> {} in {} ms",
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    ms,
                    ex);
        } else {
            log.info(
                    "Completed request: {} {} -> {} in {} ms",
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    ms);
        }
    }
}
