package com.gym.spring_core.auth;

public record AuthContext(
        String username,
        String password
) {
}
