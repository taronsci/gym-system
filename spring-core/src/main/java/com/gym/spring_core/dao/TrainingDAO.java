package com.gym.spring_core.dao;

import com.gym.spring_core.model.Training;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

@Component
public class TrainingDAO {
    private Map<String, Training> trainingStorage;

    @Autowired
    public void setTrainingStorage(Map<String, Training> storage) {
        this.trainingStorage = storage;
    }

    public void addTraining(Training training){
//        trainingStorage.put(training);
    }

    public Optional<Training> getTraining(){
//        return Optional.ofNullable(trainingStorage.get());
        return Optional.empty();
    }
}
