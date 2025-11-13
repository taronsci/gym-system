package com.gym.spring_core.data;

import com.gym.spring_core.model.TrainingType;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record TrainingData(
        long trainingId,

        @Positive(message = "Trainer ID must be positive")
        @NotNull(message = "Must specify Trainer ID")
        Long trainerId,

        @Positive(message = "Trainee ID must be positive")
        @NotNull(message = "Must specify Trainee ID")
        Long traineeId,

        @NotBlank(message = "Training name must not be blank")
        String trainingName,

        @NotNull(message = "Training type must be specified")
        Long trainingTypeId,

        @NotNull(message = "Training date must be specified")
        @FutureOrPresent(message = "Training date must be in the present or future")
        LocalDate trainingDate,

        @NotNull(message = "Training duration must be specified")
        @Positive(message = "Training duration must be positive")
        Short trainingDuration
) {
}
