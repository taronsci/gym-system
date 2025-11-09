package com.gym.spring_core.dao;

import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Training;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
public class TraineeDAO {

    private Map<Long, Trainee> traineeStorage;

    @Autowired
    public void setTraineeStorage(Map<Long, Trainee> storage) {
        this.traineeStorage = storage;
    }

    public void addTrainee(Trainee user) {
        log.debug("Adding trainee with id: {}", user.getUserId());
        traineeStorage.put(user.getUserId(), user);
    }

    public Trainee removeTrainee(Long userId) {
        log.debug("Removing trainee with id: {}", userId);
        return traineeStorage.remove(userId);
    }

    public void updateTrainee(Long userId, Trainee user) {
        log.debug("Updating trainee with id: {}", userId);
    }

    public void setTraining(Long userId, Training training) {
        log.debug("Setting Training with name {} to trainee with id: {}", training.getTrainingName(), userId);
        traineeStorage.get(userId).setCurrentTraining(training);
    }

    public Optional<Trainee> getTrainee(Long userId) {
        log.debug("Getting trainee with id: {}", userId);
        return Optional.ofNullable(traineeStorage.get(userId));
    }

    public Map<Long, Trainee> getAllTrainees() {
        log.debug("Getting all trainees");
        return Collections.unmodifiableMap(traineeStorage);
    }
}
