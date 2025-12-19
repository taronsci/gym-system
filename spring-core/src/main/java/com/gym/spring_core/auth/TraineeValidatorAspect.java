package com.gym.spring_core.auth;

import com.gym.spring_core.data.TrainingsCriteria;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;


@Slf4j
@Aspect
@Component
public class TraineeValidatorAspect {

    private TraineeValidator traineeValidator;

    public TraineeValidatorAspect(TraineeValidator traineeValidator) {
        this.traineeValidator = traineeValidator;
    }

    @Before("@annotation(TraineeAuth) && args(trainingsCriteria, ..)")
    public void validateBefore(TrainingsCriteria trainingsCriteria) {
        String traineeUsername = trainingsCriteria.username();
        traineeValidator.validate(traineeUsername);
    }

    @Before(value = "@annotation(TraineeAuth) && args(traineeUsername, ..)", argNames = "traineeUsername")
    public void validateBefore(String traineeUsername) {
        traineeValidator.validate(traineeUsername);
    }
}
