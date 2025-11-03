package com.gym.spring_core.dao;

import com.gym.spring_core.model.Training;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
public class TrainingDAO {

    private Map<Pair<Long>, Training> trainingStorage;

    @Autowired
    public void setTrainingStorage(Map<Pair<Long>, Training> storage) {
        this.trainingStorage = storage;
    }

    public void addTraining(Training training){
        log.debug("Adding training with trainerId: {} and traineeId: {} ", training.getTrainerId(), training.getTraineeId());
        Pair<Long> id = new Pair<>(training.getTrainerId(), training.getTraineeId());
        trainingStorage.put(id, training);
    }

    public Optional<Training> getTraining(Pair<Long> id){
        log.debug("Getting training with trainerId: {} and traineeId: {} ", id.trainerId(), id.traineeId());
        return Optional.ofNullable(trainingStorage.get(id));
    }
}
