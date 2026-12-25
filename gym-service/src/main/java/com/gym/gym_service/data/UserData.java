package com.gym.gym_service.data;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserData(
        @Schema(description = "First name of the user", example = "John")
        @NotBlank(message = "First name must not be empty")
        String firstName,

        @Schema(description = "Last name of the user", example = "Doe")
        @NotBlank(message = "Last name must not be empty")
        String lastName,

        @Schema(description = "Active status of the user (boolean)", example = "true")
        @NotNull(message = "Active status must be provided")
        Boolean isActive
) {
}
