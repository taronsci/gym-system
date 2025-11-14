package com.gym.spring_core.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Trainer extends User {
    Specialization specialization;
    long userId;

    Training currentTraining;
    TrainingType trainingType;

    public String toString() {
        return String.format("%s with id %d. Specialization: %s", super.toString(), userId, specialization);
    }
}
