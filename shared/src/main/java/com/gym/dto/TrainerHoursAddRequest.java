package com.gym.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record TrainerHoursAddRequest(

        @NotBlank(message = "username must be specified")
        String trainerUsername,

        @NotBlank(message = "First name must not be empty")
        String trainerFirstName,

        @NotBlank(message = "Last name must not be empty")
        String trainerLastName,

        @NotNull(message = "Active status must be provided")
        Boolean isActive,

        @NotNull(message = "Training date must be specified")
        @FutureOrPresent(message = "Training date must be in the present or future")
        LocalDateTime trainingDate,

        @NotNull(message = "Training duration must be specified")
        @Positive(message = "Training duration must be positive")
        Integer trainingDuration
) {
}
