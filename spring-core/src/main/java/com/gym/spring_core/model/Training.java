package com.gym.spring_core.model;

import java.time.Duration;
import java.time.LocalDateTime;

public class Training {
    int traineeId;
    int trainerId;

    String trainingName;
    TrainingType trainingType;
    LocalDateTime trainingDate;
    Duration trainingDuration;

//    TrainingType.TrainingTypeName trainingTypeName;
}
