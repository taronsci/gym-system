package com.gym.spring_core.dao;

import com.gym.spring_core.model.Trainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

@Component
public class TrainerDAO {

    private Map<String, Trainer> trainerStorage;

    @Autowired
    public void setTrainerStorage(Map<String, Trainer> storage) {
        this.trainerStorage = storage;
    }

    public void addTrainer(Trainer user){
        trainerStorage.put(user.getUsername(), user);
    }

    public void updateTrainer(String previousUsername, Trainer user){
        trainerStorage.put(previousUsername, user); //or get Trainer and set fields
    }

    public Optional<Trainer> getTrainer(String username){
        return Optional.ofNullable(trainerStorage.get(username));
    }
}
