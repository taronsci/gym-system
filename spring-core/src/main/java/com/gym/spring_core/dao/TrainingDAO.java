package com.gym.spring_core.dao;

import com.gym.spring_core.storage.InMemoryStorage;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TrainingDAO {
    private final Map<String, Object> trainingMap;

    public TrainingDAO(InMemoryStorage storage) {
        this.trainingMap = storage.getNamespace("training");
    }
}
