package com.zooapp.shared.infrastructure.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** Pre-request interceptor: logs the incoming request and records its start time. */
@Slf4j
@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {

    static final String START_TIME_ATTR = RequestLoggingInterceptor.class.getName() + ".startTime";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_TIME_ATTR, System.nanoTime());
        log.info("Incoming request: {} {}", request.getMethod(), request.getRequestURI());
        return true;
    }
}
