package com.gym.spring_core.security;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class JwtBlackList {
    private final Map<String, Long> blacklistedTokens = new ConcurrentHashMap<>();

    public void blacklistToken(String token, long expirationTime) {
        blacklistedTokens.put(token, expirationTime);
    }

    public boolean isBlacklisted(String token) {
        return Optional.ofNullable(blacklistedTokens.get(token))
                .filter(exp -> exp >= Instant.now().toEpochMilli())
                .map(exp -> true)
                .orElseGet(() -> {
                    blacklistedTokens.remove(token);
                    return false;
                });
    }
}
