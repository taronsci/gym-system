package com.gym.spring_core.model;

import lombok.Setter;

import java.time.Duration;
import java.time.LocalDateTime;

@Setter
public class Training {
    long traineeId;
    long trainerId;

    String trainingName;
    TrainingType trainingType;
    LocalDateTime trainingDate;
    Duration trainingDuration;

}
