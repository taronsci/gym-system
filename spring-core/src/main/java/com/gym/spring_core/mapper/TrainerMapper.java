package com.gym.spring_core.mapper;

import com.gym.spring_core.data.*;
import com.gym.spring_core.model.Trainer;

import java.util.List;

public class TrainerMapper {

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

    public static TrainerResponse toTrainerResponse(Trainer trainer) {
        return new TrainerResponse(
                trainer.getUsername(),
                trainer.getFirstName(),
                trainer.getLastName(),
                trainer.getTrainingType()
        );
    }

    public static TrainerProfileResponse toTrainerProfileResponse(Trainer trainer) {
        return new TrainerProfileResponse(
                trainer.getUsername(),
                toTrainerData(trainer),
                trainer.getTrainees().stream()
                        .map(TraineeMapper::toTraineeResponse)
                        .toList()
        );
    }

    public static TrainerListResponse toTrainerListResponse(List<Trainer> trainerList) {
        return new TrainerListResponse(
                trainerList.stream()
                        .map(TrainerMapper::toTrainerResponse).toList());
    }

}
