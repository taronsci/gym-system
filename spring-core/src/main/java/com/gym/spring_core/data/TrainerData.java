package com.gym.spring_core.data;

import com.gym.spring_core.model.Specialization;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record TrainerData(
        @Schema(description = "User account information")
        @NotNull(message = "User data must be provided")
        @Valid
        UserData userData,

        @Schema(description = "Specialization of the Trainer", example = "General")
        @NotNull(message = "Specialization must be specified")
        Specialization specialization
) {
}
