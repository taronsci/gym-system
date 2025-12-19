package com.gym.spring_core.data;

import java.util.List;

public record TraineeProfileResponse(
        String username,
        TraineeData traineeData,
        List<TrainerResponse> trainerDataList
) {
}
