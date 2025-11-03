package com.gym.spring_core.dto;

import java.time.LocalDate;

public record TraineeDTO(
    UserDTO userDTO,

    LocalDate dayOfBirth,
    String address
){}
