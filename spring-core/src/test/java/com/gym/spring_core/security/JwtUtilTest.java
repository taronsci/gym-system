package com.gym.spring_core.security;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.MalformedJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.*;

public class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
    }

    @Test
    void testGenerateTokenAndExtractUsername() {
        String username = "John.Doe";

        String token = jwtUtil.generateToken(username);
        assertNotNull(token, "Token should not be null");

        String extractedUsername = jwtUtil.extractUsername(token);
        assertEquals(username, extractedUsername, "Extracted username should match");
    }

    @Test
    void testValidateTokenValidToken() {
        String username = "John.Doe";
        String token = jwtUtil.generateToken(username);

        assertTrue(jwtUtil.validateToken(token, username), "Token should be valid for the correct username");
    }

    @Test
    void testValidateTokenWrongUsername() {
        String username = "John.Doe";
        String token = jwtUtil.generateToken(username);

        assertFalse(jwtUtil.validateToken(token, "ohn.Doe"), "Token should be invalid for wrong username");
    }

    @Test
    void testInvalidTokenThrowsException() {
        String invalidToken = "invalid.token.value";

        assertThrows(MalformedJwtException.class, () -> jwtUtil.extractUsername(invalidToken));

        boolean isValid = false;
        try {
            isValid = jwtUtil.validateToken(invalidToken, "anyUser");
        } catch (JwtException ignored) {}

        assertFalse(isValid);
    }

}
