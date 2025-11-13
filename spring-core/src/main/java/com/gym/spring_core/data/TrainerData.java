package com.gym.spring_core.data;

import com.gym.spring_core.model.Specialization;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record TrainerData(
        @NotNull(message = "User data must be provided")
        @Valid
        UserData userData,

        @NotNull(message = "Specialization must be specified")
        Specialization specialization
) {
}
