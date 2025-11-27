package com.gym.spring_core.mapper;

import com.gym.spring_core.data.*;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.Training;

import java.util.List;

public class Mapper {

    public static TraineeData toTraineeData(Trainee trainee) {
        return new TraineeData(
                new UserData(
                        trainee.getFirstName(),
                        trainee.getLastName(),
                        trainee.getIsActive()
                ),
                trainee.getDayOfBirth(),
                trainee.getAddress()
        );
    }

    public static TrainerData toTrainerData(Trainer trainer) {
        return new TrainerData(
                new UserData(
                        trainer.getFirstName(),
                        trainer.getLastName(),
                        trainer.getIsActive()
                ),
                trainer.getTrainingType().getTrainingName()
        );
    }

    public static TraineeResponse toTraineeResponse(Trainee trainee){
        return new TraineeResponse(
                trainee.getUsername(),
                trainee.getFirstName(),
                trainee.getLastName()
        );
    }

    public static TrainerResponse toTrainerResponse(Trainer trainer){
        return new TrainerResponse(
                trainer.getUsername(),
                trainer.getFirstName(),
                trainer.getLastName(),
                trainer.getTrainingType()
        );
    }

    public static TraineeProfileResponse toTraineeProfileResponse(Trainee trainee) {
        return new TraineeProfileResponse(
                toTraineeData(trainee),
                trainee.getTrainers().stream()
                        .map(Mapper::toTrainerResponse)
                        .toList()
        );
    }

    public static TrainerProfileResponse toTrainerProfileResponse(Trainer trainer) {
        return new TrainerProfileResponse(
                toTrainerData(trainer),
                trainer.getTrainees().stream()
                        .map(Mapper::toTraineeResponse)
                        .toList()
        );
    }

    public static TrainingResponse toTrainingResponse(Training training){
        return new TrainingResponse(
                training.getTrainingName(),
                training.getTrainingDate(),
                training.getTrainingType(),
                training.getTrainingDuration(),
                training.getTrainer().getUsername()
        );
    }

    public static TrainingListResponse toTrainingListResponse(List<Training> trainingList){
        return new TrainingListResponse(
                trainingList.stream()
                .map(Mapper::toTrainingResponse).toList());
    }

    public static TrainerListResponse toTrainerListResponse(List<Trainer> trainerList){
        return new TrainerListResponse(
                trainerList.stream()
                        .map(Mapper::toTrainerResponse).toList());
    }

}
