package com.gym.spring_core.service;

import com.gym.spring_core.dao.TraineeDAO;
import com.gym.spring_core.dto.TraineeData;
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
        log.info("Created trainee with username: {} ", username);

        traineeDAO.addTrainee(newTrainee);
        log.debug("Trainee added to storage with id {} and username {}", id, username);

        return newTrainee.getUserId();
    }

    public boolean updateTrainee(Long userId, TraineeData traineeData) {
        log.info("Updating trainee with id: {}", userId);

        Optional<Trainee> profile = getTrainee(userId);
        if (profile.isEmpty()) {
            log.info("Trainee with id = {} was not found in storage.", userId);
            return false;
        }

        Trainee tr = profile.get();
        log.debug("Trainee was found in storage: username = {} id = {}", tr.getUsername(), tr.getUserId());

        Optional.ofNullable(traineeData.address())
                .ifPresent(tr::setAddress);
        Optional.ofNullable(traineeData.userData().lastName())
                .ifPresent(tr::setLastName);
        Optional.ofNullable(traineeData.userData().firstName())
                .ifPresent(tr::setFirstName);

        log.debug("Trainee was found in storage: firstname = {} lastname = {}", tr.getFirstName(), tr.getLastName());

        String username = usernameGenerator.calculateUsername(userId, tr.getFirstName(), tr.getLastName());
        tr.setUsername(username);
        log.debug("Trainee username was set to: username = {}", tr.getUsername());

        Optional.ofNullable(traineeData.userData().isActive())
                .ifPresent(tr::setActive);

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
        getTrainee(userId)
                .orElseThrow(() -> new NoSuchElementException("Trainee with id " + userId + " was not found in storage."));

        String username = traineeDAO.removeTrainee(userId).getUsername();
        log.debug("Trainee successfully deleted from storage with id {} and username {}", userId, username);

        return Optional.of(username);
    }

    Optional<String> getUsername(Long userId) {
        Optional<Trainee> profile = getTrainee(userId);
        return profile.map(User::getUsername);
    }

    public Optional<Trainee> getTrainee(Long userId) {
        log.info("Selecting trainee with id: {}", userId);
        return traineeDAO.getTrainee(userId);
    }

}
