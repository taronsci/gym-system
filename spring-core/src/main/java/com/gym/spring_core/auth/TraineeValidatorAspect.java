package com.gym.spring_core.auth;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class TraineeValidatorAspect {

    private TraineeValidator traineeValidator;

    public TraineeValidatorAspect(TraineeValidator traineeValidator) {
        this.traineeValidator = traineeValidator;
    }

    @Before(value = "@annotation(TraineeAuth) && args(traineeUsername, ..)", argNames = "traineeUsername")
    public void validateBefore(String traineeUsername) {
        traineeValidator.validate(traineeUsername);
    }
}
