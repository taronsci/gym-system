package com.gym.spring_core.service;

import com.gym.spring_core.dao.TrainerDAO;
import com.gym.spring_core.dto.UserDTO;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class TrainerService {
    private TrainerDAO trainerDAO;
    private NumberGenerator numberGenerator;

    @Autowired
    public TrainerService(TrainerDAO trainerDAO){
        this.trainerDAO = trainerDAO;
    }

    @Autowired
    public void setGenerator(NumberGenerator idGenerator) {
        this.numberGenerator = idGenerator;
    }

    public Long createTrainer(UserDTO userDTO){
        log.info("Creating trainer: {} {}", userDTO.firstName(), userDTO.lastName());

        Trainer newTrainer = new Trainer();

        long id = numberGenerator.generateId();

        newTrainer.setUserId(id);
        newTrainer.setFirstName(userDTO.firstName());
        newTrainer.setLastName(userDTO.lastName());
        newTrainer.setSpecialization(userDTO.specialization());
        newTrainer.setActive(true);

        newTrainer.setPassword(numberGenerator.generatePassword());

        String username = calculateUsername(id, userDTO.firstName(),userDTO.lastName());
        newTrainer.setUsername(username);
        log.info("Created trainer with username: {} ", username);

        trainerDAO.addTrainer(newTrainer);
        log.debug("Trainee added to storage with id {} and username {}", id, username);

        return newTrainer.getUserId();
    }

    public boolean updateTrainer(Long userId, UserDTO userDTO) {
        log.info("Updating trainer with id: {}", userId);

        Optional<Trainer> profile = selectTrainer(userId);
        if(profile.isEmpty()) {
            log.info("Trainer with id = {} was not found in storage.", userId);
            return false;
        }

        Trainer tr = profile.get();
        log.debug("Trainer was found in storage: username = {} id = {}", tr.getUsername(), tr.getUserId());

        if(userDTO.specialization() != null)
            tr.setSpecialization(userDTO.specialization());
        if(userDTO.lastName() != null)
            tr.setLastName(userDTO.lastName());
        if(userDTO.firstName() != null)
            tr.setFirstName(userDTO.firstName());

        tr.setUsername(calculateUsername(userId, tr.getFirstName(), tr.getLastName()));
        log.debug("Trainer username was set to: username = {}", tr.getUsername());

        if(userDTO.isActive() != null)
            tr.setActive(userDTO.isActive());
        if(userDTO.trainingType() != null)
            tr.setTrainingType(userDTO.trainingType());

        log.debug("Trainee was successfully updated with: id= {} username = {} active status = {}",
                tr.getUserId(),
                tr.getUsername(),
                tr.isActive());
        trainerDAO.updateTrainer(userId, tr);
        log.debug("Trainee successfully updated in storage with id {} and username {}", tr.getUserId(), tr.getUsername());

        return true;
    }

    public Optional<Trainer> selectTrainer(Long userId) {
        log.info("Selecting trainer with id: {}", userId);
        return trainerDAO.getTrainer(userId);
    }

    String calculateUsername(Long userId, String firstName, String lastName){
        log.debug("Calculating username of trainer with id = {} first name = {} last name = {}", userId,firstName, lastName);

        if(firstName == null) {
            log.warn("First name shouldn't be null for username calculation for Trainer with id {}",userId);
            firstName = "";
        }if(lastName == null) {
            log.warn("Last name shouldn't be null for username calculation for Trainer with id {}",userId);
            lastName = "";
        }

        String baseUsername = firstName + "." + lastName;
        String username = baseUsername;
        int i = 1;

        while (true) {
            boolean exists = false;

            for (Trainer existing : trainerDAO.getAllTrainers().values()) {
                if (existing.getUserId() != userId && existing.getUsername().equals(username)) {
                    exists = true;
                    break;
                }
            }

            if (!exists) {
                break;
            }

            username = baseUsername + i;
            i++;
        }

        log.debug("Calculated username of trainer with id = {} first name = {} last name = {} is {}", userId,firstName, lastName, username);

        return username;
    }
}
