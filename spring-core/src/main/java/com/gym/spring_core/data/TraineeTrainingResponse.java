package com.gym.spring_core.data;

import com.gym.spring_core.model.TrainingType;

import java.time.LocalDateTime;

public record TraineeTrainingResponse(
        String trainingName,
        LocalDateTime trainingDate,
        TrainingType trainingType,
        Integer trainingDuration,
        String trainerName
){
}
