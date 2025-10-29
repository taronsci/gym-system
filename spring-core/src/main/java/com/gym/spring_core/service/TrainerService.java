package com.gym.spring_core.service;

import com.gym.spring_core.dao.TrainerDAO;
import com.gym.spring_core.dto.UserDTO;
import com.gym.spring_core.model.Trainer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TrainerService {
    private TrainerDAO trainerDAO;
    private NumberGenerator numberGenerator;

    @Autowired
    public TrainerService(TrainerDAO trainerDAO){
        this.trainerDAO = trainerDAO;
    }

    @Autowired
    public void setIdGenerator(NumberGenerator idGenerator) {
        this.numberGenerator = idGenerator;
    }

    public void createTrainer(UserDTO userDTO){
        Trainer newTrainer = new Trainer();
        newTrainer.setUserId(numberGenerator.generateId());
        newTrainer.setFirstName(userDTO.firstName());
        newTrainer.setLastName(userDTO.lastName());
        newTrainer.setSpecialization(userDTO.specialization());
        newTrainer.setTrainingType(userDTO.trainingType());

        newTrainer.setPassword(numberGenerator.generatePassword());

        StringBuilder username = new StringBuilder();
        username.append(userDTO.firstName());
        username.append(".");
        username.append(userDTO.lastName());

        String baseUsername = username.toString();
        int i = 1;
        while (trainerDAO.getTrainer(username.toString()).isPresent()) {
            username = new StringBuilder(baseUsername + i);
            i++;
        }

        newTrainer.setUsername(username.toString());

        trainerDAO.addTrainer(newTrainer);
    }

    public boolean updateTrainer(String username, UserDTO userDTO) {
        Optional<Trainer> profile = selectTrainer(username);
        if(profile.isEmpty())
            return false;

        //what to allow to update???
        trainerDAO.updateTrainer(username, profile.get());
        return true;
    }

    public Optional<Trainer> selectTrainer(String username) {
        return trainerDAO.getTrainer(username);
    }
}
