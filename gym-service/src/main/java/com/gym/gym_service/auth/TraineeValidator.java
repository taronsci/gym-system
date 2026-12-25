package com.gym.gym_service.auth;

import com.gym.gym_service.repository.TraineeRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TraineeValidator {

    private TraineeRepository traineeRepository;

    public TraineeValidator(TraineeRepository traineeRepository) {
        this.traineeRepository = traineeRepository;
    }

    public void validate(String traineeUsername) {
        log.info("Validating Trainee with username = {}", traineeUsername);
        traineeRepository.findByUsername(traineeUsername)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Trainee with username %s not found", traineeUsername)));
    }
}
