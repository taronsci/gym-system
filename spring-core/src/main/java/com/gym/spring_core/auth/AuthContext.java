package com.gym.spring_core.auth;

import jakarta.validation.constraints.NotBlank;

public record AuthContext(
        @NotBlank
        String username,

        @NotBlank
        String password
) {
}
