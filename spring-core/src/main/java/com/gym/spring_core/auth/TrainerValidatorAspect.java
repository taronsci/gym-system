package com.gym.spring_core.auth;

import com.gym.spring_core.data.TrainingsCriteria;
import lombok.extern.slf4j.Slf4j;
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

    @Before("@annotation(com.gym.spring_core.auth.TrainerAuth) && args(trainingsCriteria, ..)")
    public void validateBefore(TrainingsCriteria trainingsCriteria) {
        trainerValidator.validate(trainingsCriteria.username());
    }
}
