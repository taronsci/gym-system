package com.gym.spring_core.dao;

import com.gym.spring_core.model.Trainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TrainerDAO {

    private Map<String, Trainer> trainerStorage;

    @Autowired
    public void setTrainerStorage(Map<String, Trainer> storage) {
        this.trainerStorage = storage;
    }
}
