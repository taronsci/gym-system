package com.gym.spring_core.model;

import lombok.Getter;
import lombok.Setter;

import java.time.Duration;
import java.time.LocalDateTime;

@Setter
@Getter
public class Training {
    long trainingId;

    long traineeId;
    long trainerId;

    String trainingName;
    TrainingType trainingType;
    LocalDateTime trainingDate;
    Duration trainingDuration;

    public String toString() {
        return String.format("%s. TrainerId = %d, TraineeId = %d", trainingName, trainerId, traineeId);
    }
}
