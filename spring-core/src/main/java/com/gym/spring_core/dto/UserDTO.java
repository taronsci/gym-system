package com.gym.spring_core.dto;

import com.gym.spring_core.model.Specialization;
import com.gym.spring_core.model.TrainingType;

import java.time.LocalDate;

public record UserDTO (
    Long userId,

    String firstName,
    String lastName,

    Boolean isActive,

    //for trainee
    LocalDate dayOfBirth,
    String address,

    //for trainer
    Specialization specialization,
    TrainingType trainingType
){}
