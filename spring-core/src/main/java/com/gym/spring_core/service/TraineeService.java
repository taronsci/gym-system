package com.gym.spring_core.service;

import com.gym.spring_core.dao.TraineeDAO;
import com.gym.spring_core.dto.UserDTO;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Slf4j
@Service
public class TraineeService {

    private TraineeDAO traineeDAO;
    private NumberGenerator numberGenerator;

    @Autowired
    public TraineeService(TraineeDAO traineeDAO){
        this.traineeDAO = traineeDAO;
    }

    @Autowired
    public void setGenerator(NumberGenerator numberGenerator) {
        this.numberGenerator = numberGenerator;
    }

    public Long createTrainee(UserDTO userDTO){
        log.info("Creating trainee: {} {}", userDTO.firstName(), userDTO.lastName());

        Trainee newTrainee = new Trainee();
        long id = numberGenerator.generateId();

        newTrainee.setUserId(id);
        newTrainee.setFirstName(userDTO.firstName());
        newTrainee.setLastName(userDTO.lastName());

        newTrainee.setPassword(numberGenerator.generatePassword());
        newTrainee.setDayOfBirth(userDTO.dayOfBirth());
        newTrainee.setAddress(userDTO.address());
        newTrainee.setActive(true);

        String username = calculateUsername(id, userDTO.firstName(), userDTO.lastName());

        newTrainee.setUsername(username);
        log.info("Created trainee with username: {} ", username);

        traineeDAO.addTrainee(newTrainee);
        log.debug("Trainee added to storage with id {} and username {}", id, username);

        return newTrainee.getUserId();
    }

    public boolean updateTrainee(Long userId, UserDTO userDTO) {
        log.info("Updating trainee with id: {}", userId);

        Optional<Trainee> profile = selectTrainee(userId);
        if(profile.isEmpty()) {
            log.info("Trainee with id = {} was not found in storage.", userId);
            return false;
        }

        Trainee tr = profile.get();
        log.debug("Trainee was found in storage: username = {} id = {}", tr.getUsername(), tr.getUserId());

        if(userDTO.address() != null)
            tr.setAddress(userDTO.address());
        if(userDTO.lastName() != null)
            tr.setLastName(userDTO.lastName());
        if(userDTO.firstName() != null)
            tr.setFirstName(userDTO.firstName());

        tr.setUsername(calculateUsername(userId, tr.getFirstName(), tr.getLastName()));
        log.debug("Trainee username was set to: username = {}", tr.getUsername());

        if(userDTO.isActive() != null)
            tr.setActive(userDTO.isActive());

        log.debug("Trainee was successfully updated with: id= {} username = {} active status = {}",
                tr.getUserId(),
                tr.getUsername(),
                tr.isActive());

        traineeDAO.updateTrainee(tr.getUserId(), tr);
        log.debug("Trainee successfully updated in storage with id {} and username {}", tr.getUserId(), tr.getUsername());

        return true;
    }

    public Optional<String> deleteTrainee(Long userId) {
        log.info("Deleting trainee with id: {}", userId);
        Optional<Trainee> profile = selectTrainee(userId);
        if(profile.isEmpty()) {
            log.info("Trainee with id = {} was not found in storage.", userId);
            return Optional.empty();
        }

        Optional<String> ans = Optional.of(traineeDAO.removeTrainee(userId).getUsername());
        log.debug("Trainee successfully deleted from storage with id {} and username {}", userId, ans.get());

        return ans;
    }

    Optional<String> getUsername(Long userId){
        Optional<Trainee> profile = selectTrainee(userId);
        return profile.map(User::getUsername);
    }

    public Optional<Trainee> selectTrainee(Long userId) {
        log.info("Selecting trainee with id: {}", userId);
         return traineeDAO.getTrainee(userId);
    }

    String calculateUsername(Long userId, String firstName, String lastName){
        log.debug("Calculating username of trainee with id = {} first name = {} last name = {}", userId,firstName, lastName);

        if(firstName == null) {
            log.warn("First name shouldn't be null for username calculation for Trainee with id {}",userId);
            firstName = "";
        }if(lastName == null) {
            log.warn("Last name shouldn't be null for username calculation for Trainee with id {}",userId);
            lastName = "";
        }

        String baseUsername = firstName + "." + lastName;
        String username = baseUsername;
        int i = 1;

        while (true) {
            boolean exists = false;

            for (Trainee existing : traineeDAO.getAllTrainees().values()) {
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

        log.debug("Calculated username of trainee with id = {} first name = {} last name = {} is {}", userId,firstName, lastName, username);

        return username;
    }
}
