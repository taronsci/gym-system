package com.gym.spring_core.service;

import lombok.Getter;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Getter
@Service
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 3;
    private static final long BLOCK_TIME_MS = 5 * 60 * 1000;

    private static class Attempt {
        int count;
        long blockTime;
    }

    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    public void loginFailed(String username) {
        attempts.compute(username, (key, attempt) -> {
            attempt = Optional.ofNullable(attempt).orElse(new Attempt());

            attempt.count++;

            if (attempt.count >= MAX_ATTEMPTS) {
                attempt.blockTime = Instant.now().toEpochMilli() + BLOCK_TIME_MS;
            }

            return attempt;
        });
    }

    public void loginSucceeded(String username) {
        attempts.remove(username);
    }

    public boolean isBlocked(String username) {
        Optional<Attempt> attempt = Optional.ofNullable(attempts.get(username));
        if (attempt.isEmpty()) {
            return false;
        }

        if (attempt.get().blockTime > Instant.now().toEpochMilli()) {
            return true;
        } else if (attempt.get().blockTime == 0){
            return false;
        } else {
            attempts.remove(username);
            return false;
        }
    }
}
