package com.gym.gym_service.auth;

import com.gym.gym_service.data.TrainingsCriteria;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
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
    public void validateBefore(JoinPoint joinPoint, TrainingsCriteria trainingsCriteria) {
        log.debug(
                "TrainerAuth aspect before method {} trainerUsernameInCriteria={}",
                joinPoint.getSignature().toShortString(),
                trainingsCriteria.username()
        );
        traineeValidator.validate(trainingsCriteria.username());
    }

    @Before(value = "@annotation(TraineeAuth) && args(traineeUsername, ..)", argNames = "traineeUsername")
    public void validateBefore(JoinPoint joinPoint, String traineeUsername) {
        log.debug(
                "TraineeAuth aspect before method {} traineeUsername={}",
                joinPoint.getSignature().toShortString(),
                traineeUsername
        );
        traineeValidator.validate(traineeUsername);
    }
}
