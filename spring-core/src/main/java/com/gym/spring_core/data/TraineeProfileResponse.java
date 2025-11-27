package com.gym.spring_core.data;

import java.util.List;

public record TraineeProfileResponse(
        TraineeData traineeData,
        List<TrainerResponse> trainerDataList
) {
}
