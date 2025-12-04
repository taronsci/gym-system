package com.gym.spring_core.data;

import com.gym.spring_core.model.TrainingType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public record TrainingListRequest(
        @Schema(description = "Username of the user", example = "John.Doe")
        @NotBlank(message = "Username must not be empty")
        String username,

        @Schema(description = "Starting date of the trainings", example = "2025-11-24T12:00:00")
        LocalDateTime periodFrom,

        @Schema(description = "Ending date of the trainings", example = "2025-11-25T12:00:00")
        LocalDateTime periodTo,

        @Schema(description = "Username of the trainer, for trainee requests", example = "Jane.Doe")
        String trainerName,

        @Schema(description = "Username of the trainer, for trainer requests", example = "John.Doe")
        String traineeName,

        @Schema(description = "The type of training")
        TrainingType trainingType
) {
}
