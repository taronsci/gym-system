package com.gym.spring_core.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TrainingType {
    public enum TrainingTypeName {CROSSFIT, STRENGTH, HYPERTROPHY, CALISTHENICS, ENDURANCE}

    TrainingTypeName trainingTypeName;
}
