package com.gym.spring_core.dao;

import com.gym.spring_core.model.Trainee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TraineeDAO {

    private Map<String, Trainee> traineeStorage;

    @Autowired
    public void setTraineeStorage(Map<String, Trainee> storage) {
        this.traineeStorage = storage;
    }
}
