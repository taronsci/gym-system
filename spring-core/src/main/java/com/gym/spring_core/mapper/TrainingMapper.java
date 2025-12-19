package com.gym.spring_core.mapper;

import com.gym.spring_core.data.TraineeTrainingResponse;
import com.gym.spring_core.data.TrainerTrainingResponse;
import com.gym.spring_core.model.Training;

import java.util.List;

public class TrainingMapper {

    public static TraineeTrainingResponse toTraineeTrainingResponse(Training training) {
        return new TraineeTrainingResponse(
                training.getTrainingName(),
                training.getTrainingDate(),
                training.getTrainingType(),
                training.getTrainingDuration(),
                training.getTrainer().getUsername()
        );
    }

    public static List<TraineeTrainingResponse> toTraineeTrainingResponseList(List<Training> trainingList) {
        return trainingList.stream()
                .map(TrainingMapper::toTraineeTrainingResponse).toList();
    }

    public static TrainerTrainingResponse toTrainerTrainingResponse(Training training) {
        return new TrainerTrainingResponse(
                training.getTrainingName(),
                training.getTrainingDate(),
                training.getTrainingType(),
                training.getTrainingDuration(),
                training.getTrainee().getUsername()
        );
    }

    public static List<TrainerTrainingResponse> toTrainerTrainingResponseList(List<Training> trainingList) {
        return trainingList.stream()
                .map(TrainingMapper::toTrainerTrainingResponse).toList();
    }
}
