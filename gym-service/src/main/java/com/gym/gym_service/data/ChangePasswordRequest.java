package com.gym.gym_service.data;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record ChangePasswordRequest(
        @Schema(description = "Username of the user", example = "David.Miller")
        @NotBlank(message = "username must be specified")
        String username,

        @Schema(description = "Current password of the user", example = "pass123")
        @NotBlank(message = "old password must be specified")
        String oldPassword,

        @Schema(description = "New password of the user", example = "password1")
        @NotBlank(message = "new password must be specified")
        String newPassword
) {
}
