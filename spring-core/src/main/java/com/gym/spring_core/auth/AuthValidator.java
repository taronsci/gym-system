package com.gym.spring_core.auth;

import com.gym.spring_core.exception.InvalidCredentialsException;
import com.gym.spring_core.model.User;
import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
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
                .orElseThrow(() -> {
                    log.warn("Validation failed: username = {} not found", authContext.username());
                    return new InvalidCredentialsException();
                });

        if (!user.getPassword().equals(authContext.password())) {
            log.warn("Validation failed: incorrect password for username = {}", authContext.username());
            throw new InvalidCredentialsException();
        }

        log.info("Successfully validated user with username = {}", authContext.username());
    }
}
