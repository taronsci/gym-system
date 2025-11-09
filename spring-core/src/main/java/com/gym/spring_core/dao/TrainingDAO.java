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

    private Map<Long, Training> trainingStorage;

    @Autowired
    public void setTrainingStorage(Map<Long, Training> storage) {
        this.trainingStorage = storage;
    }

    public void addTraining(Training training) {
        log.debug("Adding training with trainerId: {} and traineeId: {} ", training.getTrainerId(), training.getTraineeId());
        trainingStorage.put(training.getTrainingId(), training);
    }

    public Optional<Training> getTraining(Long id) {
        log.debug("Getting training with trainingId: {} ", id);
        return Optional.ofNullable(trainingStorage.get(id));
    }
}
