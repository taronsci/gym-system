package com.gym.spring_core.dto;

import com.gym.spring_core.model.Specialization;
import com.gym.spring_core.model.TrainingType;

public record TrainerData(
    UserData userData,

    Specialization specialization,
    TrainingType trainingType
){}
