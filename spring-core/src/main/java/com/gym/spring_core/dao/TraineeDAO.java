package com.gym.spring_core.dao;

import com.gym.spring_core.dto.UserDTO;
import com.gym.spring_core.model.Trainee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

@Component
public class TraineeDAO {

    private Map<String, Trainee> traineeStorage;

    @Autowired
    public void setTraineeStorage(Map<String, Trainee> storage) {
        this.traineeStorage = storage;
    }

    public void addTrainee(Trainee user){
        traineeStorage.put(user.getUsername(), user);
    }

    public Trainee removeTrainee(String username){
        return traineeStorage.remove(username);
    }

    public void updateTrainee(String previousUsername, Trainee user){
        traineeStorage.put(previousUsername, user); //or get Trainee and set fields
    }

    public Optional<Trainee> getTrainee(String username){
        return Optional.ofNullable(traineeStorage.get(username));
    }
}
