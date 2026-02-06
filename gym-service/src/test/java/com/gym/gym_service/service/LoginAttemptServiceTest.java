package com.gym.gym_service.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mockStatic;

public class LoginAttemptServiceTest {

    private LoginAttemptService loginAttemptService;

    @BeforeEach
    void setUp() {
        loginAttemptService = new LoginAttemptService();
    }

    @Test
    void testLoginFailedIncrementsCountAndBlocksAfterMaxAttempts() {
        String username = "John.Doe";

        loginAttemptService.loginFailed(username);
        assertFalse(loginAttemptService.isBlocked(username));

        loginAttemptService.loginFailed(username);
        assertFalse(loginAttemptService.isBlocked(username));

        loginAttemptService.loginFailed(username);
        assertTrue(loginAttemptService.isBlocked(username));
    }

    @Test
    void testLoginSucceededResetsAttempts() {
        String username = "John.Doe";

        loginAttemptService.loginFailed(username);
        loginAttemptService.loginFailed(username);
        loginAttemptService.loginFailed(username);

        assertTrue(loginAttemptService.isBlocked(username));

        loginAttemptService.loginSucceeded(username);
        assertFalse(loginAttemptService.isBlocked(username));
    }

    @Test
    void testIsBlockedReturnsFalseIfNoAttempt() {
        String username = "John.Doe";
        assertFalse(loginAttemptService.isBlocked(username));
    }

    @Test
    void testIsBlockedClearsExpiredBlock() {
        String username = "John.Doe";

        loginAttemptService.loginFailed(username);
        loginAttemptService.loginFailed(username);
        loginAttemptService.loginFailed(username);
        assertTrue(loginAttemptService.isBlocked(username));

        long now = Instant.now().toEpochMilli();
        long futureTime = now + 5 * 60 * 1000 + 100;
        Instant a = Instant.ofEpochMilli(futureTime);

        try (MockedStatic<Instant> mocked = mockStatic(Instant.class)) {
            mocked.when(Instant::now).thenReturn(a);
            assertFalse(loginAttemptService.isBlocked(username));
            assertFalse(loginAttemptService.getAttempts().containsKey(username));
        }
    }

    @Test
    void testIsBlockedReturnsFalseIfNotBlockedYet() {
        String username = "John.Doe";

        loginAttemptService.loginFailed(username);
        loginAttemptService.loginFailed(username);

        assertFalse(loginAttemptService.isBlocked(username));
    }

}
