package com.gym.dto;

import java.util.List;

public record TrainerAnalyticsResponse(
        boolean success,
        List<TrainingMonthlyDurationResponse> payload,
        String errorCode,
        String errorMessage
) {
}
