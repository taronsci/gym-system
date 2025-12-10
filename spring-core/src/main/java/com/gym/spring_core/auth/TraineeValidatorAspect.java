package com.gym.spring_core.auth;

import com.gym.spring_core.data.TrainingsCriteria;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;


@Slf4j
@Aspect
@Component
public class TraineeValidatorAspect {

    private TraineeValidator traineeValidator;

    public TraineeValidatorAspect(TraineeValidator traineeValidator) {
        this.traineeValidator = traineeValidator;
    }

    @Pointcut("args(traineeUsername, ..)")
    private void hasTraineeUsername(String traineeUsername) {}

    @Pointcut("args(trainingsCriteria, ..)")
    private void hasTrainingsCriteria(TrainingsCriteria trainingsCriteria) {}

    @Before("@annotation(com.gym.spring_core.auth.TraineeAuth) && (hasTraineeUsername(traineeUsername) || hasTrainingsCriteria(trainingsCriteria))")
    public void validateBefore(JoinPoint joinPoint, String traineeUsername, TrainingsCriteria trainingsCriteria) {
        log.info("Validating Trainee access for method: {}", joinPoint.getSignature().getName());
        if(trainingsCriteria != null) {
            traineeUsername = trainingsCriteria.username();
        }
        traineeValidator.validate(traineeUsername);
    }
}
