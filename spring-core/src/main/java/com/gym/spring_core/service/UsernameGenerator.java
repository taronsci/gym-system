package com.gym.spring_core.service;

import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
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
        int i = 1;

        boolean exists = false;
        while (!exists) {

            for (Trainee existing : traineeRepository.findAll()) {
                if (!existing.getUserId().equals(userId) && existing.getUsername().equals(username)) {
                    exists = true;
                    break;
                }
            }

            if (!exists) {
                for (Trainer existing : trainerRepository.findAll()) {
                    if (!existing.getUserId().equals(userId) && existing.getUsername().equals(username)) {
                        exists = true;
                        break;
                    }
                }
            }

            if (!exists) {
                break;
            }

            username = baseUsername + i;
            i++;
        }

        log.info("Calculated username of trainee with id = {} is {}", userId, username);

        return username;
    }
}
