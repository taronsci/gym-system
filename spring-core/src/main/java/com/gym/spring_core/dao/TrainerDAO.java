package com.gym.spring_core.dao;

import com.gym.spring_core.storage.InMemoryStorage;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TrainerDAO {

    private final Map<String, Object> trainerMap;

    public TrainerDAO(InMemoryStorage storage) {
        this.trainerMap = storage.getNamespace("trainer");
    }
}
