package com.gym.spring_core.dto;

import com.gym.spring_core.model.Specialization;
import com.gym.spring_core.model.Training;
import com.gym.spring_core.model.TrainingType;

import java.time.LocalDate;

public record UserDTO (
    int userId,

    String firstName,
    String lastName,

    Training training, //this doesn't make sense

    //for trainee
    LocalDate dayOfBirth,
    String address,

    //for trainer
    Specialization specialization,
    TrainingType trainingType
){}
