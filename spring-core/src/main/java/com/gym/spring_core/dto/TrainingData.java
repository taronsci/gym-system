package com.gym.spring_core.dto;

import com.gym.spring_core.model.TrainingType;

import java.time.Duration;
import java.time.LocalDateTime;

public record TrainingData(
    long trainingId,

    long trainerId,
    long traineeId,

    String trainingName,
    TrainingType trainingType,
    LocalDateTime trainingDate,
    Duration trainingDuration
){}
