package com.gym.dto;

public record TrainingMonthlyDurationResponse(
        int year,
        int month,
        int durationMinutes
){
}
