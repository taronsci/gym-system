package com.gym.trainer_analytics_service.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Slf4j
@Component
public class TransactionIdFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String transactionId = request.getHeader("X-Transaction-Id");

        Optional.ofNullable(transactionId).ifPresent(id ->{
            log.info("Starting transaction with id={}", id);
            MDC.put("transactionId", id);
        });

        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove("transactionId");
        }
    }
}
