package com.gym.spring_core.mapper;

import com.gym.spring_core.data.TraineeData;
import com.gym.spring_core.data.TraineeProfileResponse;
import com.gym.spring_core.data.TraineeResponse;
import com.gym.spring_core.data.UserData;
import com.gym.spring_core.model.Trainee;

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
