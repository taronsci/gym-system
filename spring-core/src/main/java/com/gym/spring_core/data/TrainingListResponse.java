package com.gym.spring_core.data;

import java.util.List;

public record TrainingListResponse (
        List<TrainingResponse> trainingResponseList
){
}
