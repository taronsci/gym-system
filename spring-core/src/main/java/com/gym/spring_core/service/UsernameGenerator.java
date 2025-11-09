package com.gym.spring_core.service;

import com.gym.spring_core.dao.TraineeDAO;
import com.gym.spring_core.dao.TrainerDAO;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UsernameGenerator {

    private TraineeDAO traineeDAO;
    private TrainerDAO trainerDAO;

    public UsernameGenerator(TraineeDAO traineeDAO, TrainerDAO trainerDAO) {
        this.traineeDAO = traineeDAO;
        this.trainerDAO = trainerDAO;
    }

    public <T> String calculateUsername(Long userId, String firstName, String lastName) {
        log.debug("Calculating username of trainee with id = {} first name = {} last name = {}", userId, firstName, lastName);

        if (firstName == null) {
            throw new IllegalArgumentException("First name shouldn't be null for username calculation");
        }
        if (lastName == null) {
            throw new IllegalArgumentException("Last name shouldn't be null for username calculation");
        }

        String baseUsername = String.join(".", firstName, lastName);
        String username = baseUsername;
        int i = 1;

        boolean exists = false;
        while (!exists) {

            for (Trainee existing : traineeDAO.getAllTrainees().values()) {
                if (existing.getUserId() != userId && existing.getUsername().equals(username)) {
                    exists = true;
                    break;
                }
            }

            if (!exists) {
                for (Trainer existing : trainerDAO.getAllTrainers().values()) {
                    if (existing.getUserId() != userId && existing.getUsername().equals(username)) {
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

        log.debug("Calculated username of trainee with id = {} first name = {} last name = {} is {}", userId, firstName, lastName, username);

        return username;
    }
}
