package com.gym.spring_core.data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

public record TraineeData(
        @NotNull(message = "User data must be provided")
        @Valid
        UserData userData,

        @NotNull(message = "Day of birth must be provided")
        @Past(message = "Day of birth must be in the past")
        LocalDate dayOfBirth,

        @NotBlank(message = "Address must not be blank")
        String address
) {
}
