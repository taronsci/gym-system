package com.gym.gym_service.data;

import com.gym.gym_service.model.TrainingType;

public record TrainerResponse(
        String username,
        String firstName,
        String lastName,
        TrainingType trainingType
) {
}
