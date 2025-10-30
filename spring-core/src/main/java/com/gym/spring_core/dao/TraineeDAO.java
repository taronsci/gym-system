package com.gym.spring_core.dao;

import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Training;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Component
public class TraineeDAO {

    private Map<Long, Trainee> traineeStorage;

    @Autowired
    public void setTraineeStorage(Map<Long, Trainee> storage) {
        this.traineeStorage = storage;
    }

    public void addTrainee(Trainee user){
        traineeStorage.put(user.getUserId(), user);
    }

    public Trainee removeTrainee(Long userId){
        return traineeStorage.remove(userId);
    }

    public void updateTrainee(Long userId, Trainee user){
    }

    public void setTraining(Long userId, Training training){
        traineeStorage.get(userId).setCurrentTraining(training);
    }

    public Optional<Trainee> getTrainee(Long userId){
        return Optional.ofNullable(traineeStorage.get(userId));
    }

    public Map<Long, Trainee> getAllTrainees() {
        return Collections.unmodifiableMap(traineeStorage);
    }
}
