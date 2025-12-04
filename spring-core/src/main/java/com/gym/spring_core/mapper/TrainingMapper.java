package com.gym.spring_core.mapper;

import com.gym.spring_core.data.TrainingListResponse;
import com.gym.spring_core.data.TrainingResponse;
import com.gym.spring_core.model.Training;

import java.util.List;

public class TrainingMapper {

    public static TrainingResponse toTrainingResponse(Training training) {
        return new TrainingResponse(
                training.getTrainingName(),
                training.getTrainingDate(),
                training.getTrainingType(),
                training.getTrainingDuration(),
                training.getTrainer().getUsername()
        );
    }

    public static TrainingListResponse toTrainingListResponse(List<Training> trainingList) {
        return new TrainingListResponse(
                trainingList.stream()
                        .map(TrainingMapper::toTrainingResponse).toList());
    }
}
