package com.gym.spring_core.data;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

public record TraineeData(
        @Schema(description = "User account information")
        @NotNull(message = "User data must be provided")
        @Valid
        UserData userData,

        @Schema(description = "Optional date of birth", example = "2000-01-15")
        @Past(message = "Day of birth must be in the past")
        LocalDate dateOfBirth,

        @Schema(description = "Optional address", example = "123 Main St")
        String address
) {
}
