package com.gym.spring_core.data;

import com.gym.spring_core.model.TrainingType;

import java.time.LocalDate;

public record TrainingResponse(
        String trainingName,
        LocalDate trainingDate,
        TrainingType trainingType,
        Short trainingDuration,
        String trainerUsername
){
}
