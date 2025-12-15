package com.gym.spring_core.auth;

import com.gym.spring_core.model.User;
import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class AuthValidator {

    private TraineeRepository traineeRepository;
    private TrainerRepository trainerRepository;

    public AuthValidator(TraineeRepository traineeRepository, TrainerRepository trainerRepository) {
        this.traineeRepository = traineeRepository;
        this.trainerRepository = trainerRepository;
    }

    public void validate(AuthContext authContext) {
        log.info("Validating user with username = {}", authContext.username());
        User user = traineeRepository.findByUsername(authContext.username())
                .map(u -> (User) u)
                .or(() -> trainerRepository.findByUsername(authContext.username()))
                .orElseThrow(() -> new EntityNotFoundException(String.format("User with username %s not found", authContext.username())));

        if (!user.getPassword().equals(authContext.password())) {
            throw new IllegalArgumentException("Validation Failed");
        }
        log.info("Successfully validated user with username = {}", authContext.username());
    }
}
