package com.gym.trainer_analytics_service.security;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
public class ApiKeyAuthFilterTest {

    @Mock
    private ApiKeyProperties props;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private ApiKeyAuthFilter filter;

    private StringWriter responseWriter;

    @BeforeEach
    void setup() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void testDoFilterInternalValidApiKeyPassesFilter() throws ServletException, IOException {
        when(request.getHeader("X-API-KEY")).thenReturn("valid-key");
        when(props.header()).thenReturn("X-API-KEY");
        when(props.value()).thenReturn("valid-key");

        filter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals("apiKeyUser", SecurityContextHolder.getContext().getAuthentication().getName());
        assertEquals(Collections.emptyList(), SecurityContextHolder.getContext().getAuthentication().getAuthorities());
    }

    @Test
    void testDoFilterInternalMissingApiKeyReturns401() throws ServletException, IOException {
        when(request.getHeader("X-API-KEY")).thenReturn(null);
        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getMethod()).thenReturn("GET");

        responseWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(responseWriter);
        when(response.getWriter()).thenReturn(writer);
        when(props.header()).thenReturn("X-API-KEY");

        filter.doFilterInternal(request, response, filterChain);

        verify(response).setStatus(HttpStatus.UNAUTHORIZED.value());
        verify(filterChain, never()).doFilter(any(), any());
        assertTrue(responseWriter.toString().contains("Missing or invalid API key"));
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testDoFilterInternalInvalidApiKeyReturns401() throws ServletException, IOException {
        when(request.getHeader("X-API-KEY")).thenReturn("wrong-key");
        when(request.getRequestURI()).thenReturn("/api/test");
        when(request.getMethod()).thenReturn("POST");

        responseWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(responseWriter);
        when(response.getWriter()).thenReturn(writer);
        when(props.header()).thenReturn("X-API-KEY");
        when(props.value()).thenReturn("valid-key");

        filter.doFilterInternal(request, response, filterChain);

        verify(response).setStatus(HttpStatus.UNAUTHORIZED.value());
        verify(filterChain, never()).doFilter(any(), any());
        assertTrue(responseWriter.toString().contains("Missing or invalid API key"));
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void testShouldNotFilterExcludedPathReturnsTrue() {
        when(request.getRequestURI()).thenReturn("/h2-console/some-path");

        boolean result = filter.shouldNotFilter(request);

        assertTrue(result);
    }

    @Test
    void testShouldNotFilterNormalPathReturnsFalse() {
        when(request.getRequestURI()).thenReturn("/api/test");

        boolean result = filter.shouldNotFilter(request);

        assertFalse(result);
    }

}
