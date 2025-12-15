package com.gym.spring_core.data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

public record TraineeData(
        @NotNull(message = "User data must be provided")
        @Valid
        UserData userData,

        @Past(message = "Day of birth must be in the past")
        LocalDate dayOfBirth,

        String address
) {
}
