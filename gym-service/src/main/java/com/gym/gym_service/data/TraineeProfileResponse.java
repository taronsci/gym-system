package com.gym.gym_service.data;

import java.util.List;

public record TraineeProfileResponse(
        String username,
        TraineeData traineeData,
        List<TrainerResponse> trainerDataList
) {
}
