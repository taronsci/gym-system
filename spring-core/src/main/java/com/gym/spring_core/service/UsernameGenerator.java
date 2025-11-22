package com.gym.spring_core.service;

import com.gym.spring_core.repository.TraineeRepository;
import com.gym.spring_core.repository.TrainerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
public class UsernameGenerator {

    private TraineeRepository traineeRepository;
    private TrainerRepository trainerRepository;

    public UsernameGenerator(TraineeRepository traineeRepository, TrainerRepository trainerRepository) {
        this.traineeRepository = traineeRepository;
        this.trainerRepository = trainerRepository;
    }

    public String calculateUsername(Long userId, String firstName, String lastName) {
        log.debug("Calculating username of trainee with id = {} first name = {} last name = {}", userId, firstName, lastName);

        Optional.ofNullable(firstName).orElseThrow(() -> new IllegalArgumentException("First name shouldn't be null for username calculation"));
        Optional.ofNullable(lastName).orElseThrow(() -> new IllegalArgumentException("Last name shouldn't be null for username calculation"));

        String baseUsername = String.join(".", firstName, lastName);
        String username = baseUsername;
        int i = 0;

        boolean existsInTrainees;
        boolean existsInTrainers;
        do {
            boolean result = Optional.ofNullable(userId).isEmpty();

            existsInTrainees = result
                    ? traineeRepository.existsByUsername(username)
                    : traineeRepository.existsByUsernameAndUserIdNot(username, userId);

            existsInTrainers = result
                    ? trainerRepository.existsByUsername(username)
                    : trainerRepository.existsByUsernameAndUserIdNot(username, userId);

            if (existsInTrainees || existsInTrainers) {
                i++;
                username = baseUsername + i;
            }
        } while (existsInTrainees || existsInTrainers);

        log.info("Calculated username of trainee with id = {} is {}", userId, username);

        return username;
    }
}
