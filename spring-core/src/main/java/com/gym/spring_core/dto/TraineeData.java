package com.gym.spring_core.dto;

import java.time.LocalDate;

public record TraineeData(
    UserData userData,

    LocalDate dayOfBirth,
    String address
){}
