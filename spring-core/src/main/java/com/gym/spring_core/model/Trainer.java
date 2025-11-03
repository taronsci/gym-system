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
}
