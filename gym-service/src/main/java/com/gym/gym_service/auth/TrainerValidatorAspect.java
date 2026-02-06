package com.gym.gym_service.auth;

import com.gym.gym_service.data.TrainerListRequest;
import com.gym.gym_service.data.TrainingsCriteria;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class TrainerValidatorAspect {

    private TrainerValidator trainerValidator;

    public TrainerValidatorAspect(TrainerValidator trainerValidator) {
        this.trainerValidator = trainerValidator;
    }

    @Before("@annotation(TrainerAuth) && args(trainingsCriteria, ..)")
    public void validateBefore(JoinPoint joinPoint, TrainingsCriteria trainingsCriteria) {
        log.debug(
                "TrainerAuth aspect before method {} trainerUsernameInCriteria={}",
                joinPoint.getSignature().toShortString(),
                trainingsCriteria.username()
        );
        trainerValidator.validate(trainingsCriteria.username());
    }

    @Before(value = "@annotation(TrainerAuth) && args(trainerUsername, ..)", argNames = "trainerUsername")
    public void validateBefore(JoinPoint joinPoint, String trainerUsername) {
        log.debug(
                "TrainerAuth aspect before method {} trainerUsername={}",
                joinPoint.getSignature().toShortString(),
                trainerUsername
        );
        trainerValidator.validate(trainerUsername);
    }

    @Before(value = "@annotation(TrainerAuth) && args(trainerList, ..)", argNames = "trainerList")
    public void validateBefore(JoinPoint joinPoint, TrainerListRequest trainerList) {
        log.debug(
                "TrainerAuth aspect before method {} trainerUsernameList={}",
                joinPoint.getSignature().toShortString(),
                trainerList.trainerUsernameList()
        );
        trainerList.trainerUsernameList()
                .forEach(t -> trainerValidator.validate(t));
    }
}
