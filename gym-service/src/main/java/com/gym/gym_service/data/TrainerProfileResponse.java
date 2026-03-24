package com.gym.gym_service.data;

import java.util.List;

public record TrainerProfileResponse(
        String username,
        TrainerData trainerData,
        List<TraineeResponse> traineeDataList
) {
}
