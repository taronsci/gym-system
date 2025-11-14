package com.gym.spring_core.service;

import com.gym.spring_core.dao.TraineeDAO;
import com.gym.spring_core.data.TraineeData;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.Optional;

@Slf4j
@Service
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

    public Long createTrainee(TraineeData traineeData) {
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

        return newTrainee.getUserId();
    }

    public Trainee updateTrainee(Long userId, TraineeData traineeData) {
        log.info("Updating trainee with id: {}", userId);

        Trainee tr = getTrainee(userId)
                .orElseThrow(() -> new IllegalArgumentException(String.format("Trainee with id %d not found in storage", userId)));

        log.debug("Trainee was found in storage: username = {} id = {}", tr.getUsername(), tr.getUserId());

        Optional.ofNullable(traineeData.address())
                .ifPresent(tr::setAddress);
        Optional.ofNullable(traineeData.userData().lastName())
                .ifPresent(tr::setLastName);
        Optional.ofNullable(traineeData.userData().firstName())
                .ifPresent(tr::setFirstName);

        String username = usernameGenerator.calculateUsername(userId, tr.getFirstName(), tr.getLastName());
        tr.setUsername(username);

        Optional.ofNullable(traineeData.userData().isActive())
                .ifPresent(tr::setActive);

        log.debug("Trainee was successfully updated with: id= {} username = {} active status = {}",
                tr.getUserId(),
                tr.getUsername(),
                tr.isActive());

        log.info("Updating Trainee with id {} and username {}", tr.getUserId(), tr.getUsername());
        traineeDAO.updateTrainee(tr);

        return tr;
    }

    public Optional<String> deleteTrainee(Long userId) {
        log.info("Deleting trainee with id: {}", userId);
        getTrainee(userId)
                .orElseThrow(() -> new NoSuchElementException(String.format("Trainee with id %d was not found in storage.", userId)));

        String username = traineeDAO.removeTrainee(userId).getUsername();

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
