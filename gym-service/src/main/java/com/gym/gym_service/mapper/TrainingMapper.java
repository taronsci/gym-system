package com.gym.gym_service.mapper;

import com.gym.dto.TrainerHoursDeleteRequest;
import com.gym.dto.TrainerHoursAddRequest;
import com.gym.gym_service.data.TraineeTrainingResponse;
import com.gym.gym_service.data.TrainerTrainingResponse;
import com.gym.gym_service.model.Trainer;
import com.gym.gym_service.model.Training;

import java.util.List;

public class TrainingMapper {

    public static TraineeTrainingResponse toTraineeTrainingResponse(Training training) {
        return new TraineeTrainingResponse(
                training.getUuid(),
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
                training.getUuid(),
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

    public static TrainerHoursAddRequest toTrainerHoursRequest(Training training) {
        Trainer tr = training.getTrainer();
        return new TrainerHoursAddRequest(
                tr.getUsername(),
                tr.getFirstName(),
                tr.getLastName(),
                tr.getIsActive(),
                training.getTrainingDate(),
                training.getTrainingDuration()
        );
    }

    public static TrainerHoursDeleteRequest toTrainerHoursDeleteRequest(Training training) {
        return new TrainerHoursDeleteRequest(
                training.getTrainer().getUsername(),
                training.getTrainingDate(),
                training.getTrainingDuration()
        );
    }
}
