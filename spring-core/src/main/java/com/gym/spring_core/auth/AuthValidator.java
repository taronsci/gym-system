package com.gym.spring_core.auth;

import com.gym.spring_core.exception.InvalidCredentialsException;
import com.gym.spring_core.model.User;
import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AuthValidator {

    private TraineeRepository traineeRepository;
    private TrainerRepository trainerRepository;
    private Counter adminValidationCounter;

    public AuthValidator(TraineeRepository traineeRepository,
                         TrainerRepository trainerRepository,
                         MeterRegistry meterRegistry) {
        this.traineeRepository = traineeRepository;
        this.trainerRepository = trainerRepository;

        this.adminValidationCounter = Counter.builder("login_attempts_with_username_admin_total")
                .description("total number of login attempts with username containing word admin")
                .register(meterRegistry);
    }

    public void validate(AuthContext authContext) {
        log.info("Validating user with username = {}", authContext.username());
        User user = traineeRepository.findByUsername(authContext.username())
                .map(u -> (User) u)
                .or(() -> trainerRepository.findByUsername(authContext.username()))
                .orElseThrow(() -> {
                    log.warn("Validation failed: username = {} not found", authContext.username());
                    if(authContext.username().toLowerCase().contains("admin")) {
                        adminValidationCounter.increment();
                    }
                    return new InvalidCredentialsException();
                });

        if (!user.getPassword().equals(authContext.password())) {
            log.warn("Validation failed: incorrect password for username = {}", authContext.username());
            if(authContext.username().toLowerCase().contains("admin")) {
                adminValidationCounter.increment();
            }
            throw new InvalidCredentialsException();
        }

        log.info("Successfully validated user with username = {}", authContext.username());
    }
}
