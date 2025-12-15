package com.gym.spring_core.auth;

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

    @Before(value = "@annotation(TrainerAuth) && args(trainerUsername, ..)", argNames = "trainerUsername")
    public void validateBefore(String trainerUsername) {
        trainerValidator.validate(trainerUsername);
    }
}
