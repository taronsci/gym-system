package com.gym.spring_core.data;

import com.gym.spring_core.model.TrainingType;

public record TrainerResponse(
        String username,
        String firstName,
        String lastName,
        TrainingType trainingType
) {
}
