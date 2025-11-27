package com.gym.spring_core.data;

import com.gym.spring_core.model.TrainingType;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record TrainingListRequest(
        @NotBlank(message = "Username must not be empty")
        String username,
        LocalDate periodFrom,
        LocalDate periodTo,
        String trainerName,
        String traineeName,
        TrainingType trainingType
) {
}
