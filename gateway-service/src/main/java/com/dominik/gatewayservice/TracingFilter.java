package com.dominik.gatewayservice;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class TracingFilter extends OncePerRequestFilter {
    private static final Logger LOGGER = LoggerFactory.getLogger(TracingFilter.class);
    private static final String HEADER = "X-Request-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String requestId = generateId();
        request.setAttribute(HEADER, requestId);
        LOGGER.info("Received {} request with id: {} | uri: {}",
                request.getMethod(),
                requestId,
                request.getRequestURI());
        filterChain.doFilter(request, response);
    }

    private String generateId(){
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
