package com.gym.spring_core.data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UserData(
        Long userId,

        @NotBlank(message = "First name must not be empty")
        String firstName,

        @NotBlank(message = "Last name must not be empty")
        String lastName,

        @NotNull(message = "Active status must be provided")
        Boolean isActive
) {
}
