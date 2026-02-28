package com.gym.gym_service.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;

@Slf4j
@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;
    private final JwtBlackList jwtBlackList;

    public JwtFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService, JwtBlackList jwtBlackList) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
        this.jwtBlackList = jwtBlackList;
    }

    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String authHeader = request.getHeader("Authorization");

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);

                if (jwtBlackList.isBlacklisted(token)) {
                    log.warn("Returning 401 UNAUTHORIZED: Token is blacklisted");
                    sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Token has been logged out");
                    return;
                }

                String username;
                try {
                    username = jwtUtil.extractUsername(token);
                } catch (ExpiredJwtException e) {
                    if (request.getRequestURI().equals("/users/login")) {
                        log.info("Expired token - proceeding with login request");
                        filterChain.doFilter(request, response);
                        return;
                    }
                    throw e;
                }

                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                    if (jwtUtil.validateToken(token, userDetails.getUsername())) {
                        UsernamePasswordAuthenticationToken authToken =
                                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                    }
                }
            }
            filterChain.doFilter(request, response);

        } catch (JwtException ex) {
            log.warn("Returning 401 UNAUTHORIZED: {}", ex.getMessage(), ex);
            sendError(response, HttpServletResponse.SC_UNAUTHORIZED, "Token is invalid or expired");
        }
    }

    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        new ObjectMapper().writeValue(response.getWriter(), Map.of("error", message));
    }
}
