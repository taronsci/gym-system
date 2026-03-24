package com.gym.gym_service.data;

import com.gym.gym_service.model.TrainingType;

import java.time.LocalDateTime;
import java.util.UUID;

public record TrainerTrainingResponse(
        UUID uuid,
        String trainingName,
        LocalDateTime trainingDate,
        TrainingType trainingType,
        Integer trainingDuration,
        String traineeName
){
}
