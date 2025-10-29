package com.gym.spring_core.dto;

import com.gym.spring_core.model.TrainingType;

import java.time.Duration;
import java.time.LocalDateTime;

public record TrainingDTO (
    long traineeId,
    long trainerId,

    String trainingName,
    TrainingType trainingType,
    LocalDateTime trainingDate,
    Duration trainingDuration
){}
