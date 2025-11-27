package com.gym.spring_core.data;

import com.gym.spring_core.model.TrainingType;

import java.util.List;

public record TrainingTypeListResponse (
        List<TrainingType> trainingTypeList
){
}
