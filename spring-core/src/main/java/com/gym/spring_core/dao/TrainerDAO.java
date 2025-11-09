package com.gym.spring_core.dao;

import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.Training;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
public class TrainerDAO {

    private Map<Long, Trainer> trainerStorage;

    @Autowired
    public void setTrainerStorage(Map<Long, Trainer> storage) {
        this.trainerStorage = storage;
    }

    public void addTrainer(Trainer user) {
        log.debug("Adding trainer with id: {}", user.getUserId());
        trainerStorage.put(user.getUserId(), user);
    }

    public void updateTrainer(Long userId, Trainer user) {
        log.debug("Updating trainer with id: {}", userId);
    }

    public void setTraining(Long userId, Training training) {
        log.debug("Setting Training with name {} to trainer with id: {}", training.getTrainingName(), userId);
        trainerStorage.get(userId).setCurrentTraining(training);
    }

    public Optional<Trainer> getTrainer(Long userId) {
        log.debug("Getting trainer with id: {}", userId);
        return Optional.ofNullable(trainerStorage.get(userId));
    }

    public Map<Long, Trainer> getAllTrainers() {
        log.debug("Getting all trainers");
        return Collections.unmodifiableMap(trainerStorage);
    }
}
