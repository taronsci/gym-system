package com.gym.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record TrainerHoursDeleteRequest(
        @NotBlank(message = "username must be specified")
        String trainerUsername,

        @NotNull(message = "Training date must be specified")
        @FutureOrPresent(message = "Training date must be in the present or future")
        LocalDateTime trainingDate,

        @NotNull(message = "Training duration must be specified")
        @Positive(message = "Training duration must be positive")
        Integer trainingDuration
) {
}
