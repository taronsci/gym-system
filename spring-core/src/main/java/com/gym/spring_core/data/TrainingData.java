package com.gym.spring_core.data;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record TrainingData(
        @Schema(description = "Username of the trainer", example = "David.Miller")
        @NotBlank(message = "Trainer username must not be blank")
        String trainerUsername,

        @Schema(description = "Username of the trainee", example = "Carol.Davis")
        @NotBlank(message = "Trainee username must not be blank")
        String traineeUsername,

        @Schema(description = "Name of the training", example = "General Fitness")
        @NotBlank(message = "Training name must not be blank")
        String trainingName,

        @Schema(description = "Type id of the training", example = "1")
        @NotNull(message = "Training type must be specified")
        Long trainingTypeId,

        @Schema(description = "Date of the training", example = "2025-11-30T14:00:00")
        @NotNull(message = "Training date must be specified")
        @FutureOrPresent(message = "Training date must be in the present or future")
        LocalDateTime trainingDate,

        @Schema(description = "Duration of the training in minutes", example = "60")
        @NotNull(message = "Training duration must be specified")
        @Positive(message = "Training duration must be positive")
        Integer trainingDuration
) {
}
