package com.gym.spring_core.dao;

import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.Training;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Component
public class TrainerDAO {

    private Map<Long, Trainer> trainerStorage;

    @Autowired
    public void setTrainerStorage(Map<Long, Trainer> storage) {
        this.trainerStorage = storage;
    }

    public void addTrainer(Trainer user){
        trainerStorage.put(user.getUserId(), user);
    }

    public void updateTrainer(Long userId, Trainer user){
    }

    public void setTraining(Long userId, Training training){
        trainerStorage.get(userId).setCurrentTraining(training);
    }

    public Optional<Trainer> getTrainer(Long username){
        return Optional.ofNullable(trainerStorage.get(username));
    }
    public Map<Long, Trainer> getAllTrainers() {
        return Collections.unmodifiableMap(trainerStorage);
    }
}
