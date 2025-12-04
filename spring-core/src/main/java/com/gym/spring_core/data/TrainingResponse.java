package com.gym.spring_core.data;

import com.gym.spring_core.model.TrainingType;

import java.time.LocalDateTime;

public record TrainingResponse(
        String trainingName,
        LocalDateTime trainingDate,
        TrainingType trainingType,
        Integer trainingDuration,
        String trainerUsername
){
}
