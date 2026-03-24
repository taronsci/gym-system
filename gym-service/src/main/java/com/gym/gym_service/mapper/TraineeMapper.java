package com.gym.gym_service.mapper;

import com.gym.gym_service.data.TraineeData;
import com.gym.gym_service.data.TraineeProfileResponse;
import com.gym.gym_service.data.TraineeResponse;
import com.gym.gym_service.data.UserData;
import com.gym.gym_service.model.Trainee;

public class TraineeMapper {

    public static TraineeData toTraineeData(Trainee trainee) {
        return new TraineeData(
                new UserData(
                        trainee.getFirstName(),
                        trainee.getLastName(),
                        trainee.getIsActive()
                ),
                trainee.getDateOfBirth(),
                trainee.getAddress()
        );
    }

    public static TraineeResponse toTraineeResponse(Trainee trainee) {
        return new TraineeResponse(
                trainee.getUsername(),
                trainee.getFirstName(),
                trainee.getLastName()
        );
    }

    public static TraineeProfileResponse toTraineeProfileResponse(Trainee trainee) {
        return new TraineeProfileResponse(
                trainee.getUsername(),
                toTraineeData(trainee),
                trainee.getTrainers().stream()
                        .map(TrainerMapper::toTrainerResponse)
                        .toList()
        );
    }
}
