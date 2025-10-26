package com.gym.spring_core.dao;

import com.gym.spring_core.storage.InMemoryStorage;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TraineeDAO {

    private final Map<String, Object> traineeMap;

    public TraineeDAO(InMemoryStorage storage) {
        this.traineeMap = storage.getNamespace("trainee");
    }

}
