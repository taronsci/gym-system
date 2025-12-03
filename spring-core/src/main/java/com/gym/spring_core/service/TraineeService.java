package com.gym.spring_core.service;

import com.gym.spring_core.dao.TraineeDAO;
import com.gym.spring_core.data.TraineeData;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.User;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.NoSuchElementException;
import java.util.Optional;

@Slf4j
@Service
@Validated
public class TraineeService {

    private TraineeDAO traineeDAO;
    private NumberGenerator numberGenerator;
    private UsernameGenerator usernameGenerator;

    @Autowired
    public TraineeService(TraineeDAO traineeDAO) {
        this.traineeDAO = traineeDAO;
    }

    @Autowired
    public void setNumberGenerator(NumberGenerator numberGenerator) {
        this.numberGenerator = numberGenerator;
    }

    @Autowired
    public void setUsernameGenerator(UsernameGenerator usernameGenerator) {
        this.usernameGenerator = usernameGenerator;
    }

    public Long createTrainee(@Valid TraineeData traineeData) {
        String firstName = traineeData.userData().firstName();
        String lastName = traineeData.userData().lastName();
        log.info("Creating trainee: {} {}", firstName, lastName);

        Trainee newTrainee = new Trainee();
        long id = numberGenerator.generateId();

        newTrainee.setUserId(id);
        newTrainee.setFirstName(firstName);
        newTrainee.setLastName(lastName);

        newTrainee.setPassword(numberGenerator.generatePassword());
        newTrainee.setDayOfBirth(traineeData.dayOfBirth());
        newTrainee.setAddress(traineeData.address());
        newTrainee.setActive(true);

        String username = usernameGenerator.calculateUsername(id, firstName, lastName);
        newTrainee.setUsername(username);

        log.info("Creating Trainee with id {} and username {}", id, username);
        traineeDAO.addTrainee(newTrainee);
        log.info("Successfully created Trainee with id {} and username {}", id, username);

        return newTrainee.getUserId();
    }

    public Trainee updateTrainee(Long userId, @Valid TraineeData traineeData) {
        log.info("Updating trainee with id: {}", userId);

        Trainee tr = getTrainee(userId)
                .orElseThrow(() -> new IllegalArgumentException(String.format("Trainee with id %d not found in storage", userId)));

        log.debug("Trainee was found in storage: username = {} id = {}", tr.getUsername(), tr.getUserId());

        String username = usernameGenerator.calculateUsername(userId, traineeData.userData().firstName(), traineeData.userData().lastName());

        log.info("Updating Trainee with id {} and username {}", tr.getUserId(), tr.getUsername());
        traineeDAO.updateTrainee(userId, username, traineeData);
        log.debug("Trainee was successfully updated with: id= {} username = {} active status = {}",
                tr.getUserId(),
                tr.getUsername(),
                tr.isActive());

        return tr;
    }

    public Optional<String> deleteTrainee(Long userId) {
        log.info("Deleting trainee with id: {}", userId);
        getTrainee(userId)
                .orElseThrow(() -> new NoSuchElementException(String.format("Trainee with id %d was not found in storage.", userId)));

        String username = traineeDAO.removeTrainee(userId).getUsername();
        log.info("Successfully deleted trainee with id: {}", userId);

        return Optional.of(username);
    }

    public Optional<String> getUsername(Long userId) {
        Optional<Trainee> profile = getTrainee(userId);
        return profile.map(User::getUsername);
    }

    public Optional<Trainee> getTrainee(Long userId) {
        log.info("Fetching trainee with id: {}", userId);
        return traineeDAO.getTrainee(userId);
    }

}
