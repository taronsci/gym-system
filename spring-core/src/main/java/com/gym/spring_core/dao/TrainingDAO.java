package com.gym.spring_core.dao;

import com.gym.spring_core.model.Training;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

@Component
public class TrainingDAO {

    private Map<Pair<Long>,Training> trainingStorage;

    @Autowired
    public void setTrainingStorage(Map<Pair<Long>, Training> storage) {
        this.trainingStorage = storage;
    }

    public void addTraining(Training training){
        Pair<Long> id = new Pair<>(training.getTrainerId(), training.getTraineeId());
        trainingStorage.put(id, training);
    }

    public Optional<Training> getTraining(Pair<Long> id){
        return Optional.ofNullable(trainingStorage.get(id));
    }
}
