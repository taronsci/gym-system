package com.gym.gym_service.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class JwtBlackListTest {
    private JwtBlackList jwtBlackList;

    @BeforeEach
    void setUp() {
        jwtBlackList = new JwtBlackList();
    }

    @Test
    void testTokenIsBlacklisted() {
        String token = "token123";
        long futureTime = Instant.now().toEpochMilli() + 10000;

        jwtBlackList.blacklistToken(token, futureTime);

        assertTrue(jwtBlackList.isBlacklisted(token), "Token should be blacklisted");
    }

    @Test
    void testTokenIsExpired() {
        String token = "tokenExpired";
        long pastTime = Instant.now().toEpochMilli() - 1000;

        jwtBlackList.blacklistToken(token, pastTime);

        assertFalse(jwtBlackList.isBlacklisted(token), "Token should not be blacklisted (expired)");
        assertFalse(jwtBlackList.isBlacklisted(token), "Token should be removed after expiration check");
    }

    @Test
    void testTokenNotBlacklisted() {
        String token = "nonexistentToken";

        assertFalse(jwtBlackList.isBlacklisted(token), "Token should not be blacklisted");
    }
}
