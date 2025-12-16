package com.gym.spring_core.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record AuthContext(
        @NotBlank
        @Schema(description = "Username of the user", example = "David.Miller")
        String username,

        @NotBlank
        @Schema(description = "Password of the user", example = "pass123")
        String password
) {
}
