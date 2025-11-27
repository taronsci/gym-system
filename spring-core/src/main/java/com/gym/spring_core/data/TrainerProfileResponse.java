package com.gym.spring_core.data;

import java.util.List;

public record TrainerProfileResponse(
        TrainerData trainerData,
        List<TraineeResponse> traineeDataList
) {
}
