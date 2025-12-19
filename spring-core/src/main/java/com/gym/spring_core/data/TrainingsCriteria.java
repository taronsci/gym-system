package com.gym.spring_core.data;

import com.gym.spring_core.model.Specialization;
import com.gym.spring_core.model.TrainingType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

public record TrainingsCriteria(
        @Schema(description = "Username of the user", example = "John.Doe")
        @NotBlank(message = "Username must not be empty")
        String username,

        @Schema(description = "Starting date of the trainings", example = "2025-11-24T12:00:00")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime periodFrom,

        @Schema(description = "Ending date of the trainings", example = "2025-12-24T12:00:00")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime periodTo,

        @Schema(description = "Username of the trainer, for trainee requests", example = "David.Miller")
        String trainerName,

        @Schema(description = "Username of the trainee, for trainer requests", example = "Alice.Smith")
        String traineeName,

        @Schema(description = "The type of training", example = "PHYSICAL_THERAPY")
        Specialization trainingTypeName
) {
}
