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
    public void setGenerator(NumberGenerator idGenerator) {
        this.numberGenerator = idGenerator;
    }

    public Long createTrainer(UserDTO userDTO){
        Trainer newTrainer = new Trainer();

        long id = numberGenerator.generateId();
        newTrainer.setUserId(id);
        newTrainer.setFirstName(userDTO.firstName());
        newTrainer.setLastName(userDTO.lastName());
        newTrainer.setSpecialization(userDTO.specialization());
        newTrainer.setActive(true);

        newTrainer.setPassword(numberGenerator.generatePassword());

        String username = calculateUsername(id, userDTO.firstName(),userDTO.lastName());

        newTrainer.setUsername(username);

        trainerDAO.addTrainer(newTrainer);
        return newTrainer.getUserId();
    }

    public boolean updateTrainer(Long userId, UserDTO userDTO) {
        Optional<Trainer> profile = selectTrainer(userId);
        if(profile.isEmpty())
            return false;

        Trainer tr = profile.get();
        if(userDTO.specialization() != null)
            tr.setSpecialization(userDTO.specialization());
        if(userDTO.lastName() != null || userDTO.firstName() != null) {
            String fn = userDTO.firstName();
            String ln = userDTO.lastName();

            tr.setLastName(ln);
            tr.setFirstName(fn);
            tr.setUsername(calculateUsername(tr.getUserId(), fn, ln));
        }
        if(userDTO.isActive() != null)
            tr.setActive(userDTO.isActive());
        if(userDTO.trainingType() != null)
            tr.setTrainingType(userDTO.trainingType());

        trainerDAO.updateTrainer(userId, tr);

        return true;
    }

    public Optional<Trainer> selectTrainer(Long userId) {
        return trainerDAO.getTrainer(userId);
    }

    private String calculateUsername(Long userId, String firstName, String lastName){
        StringBuilder username = new StringBuilder();
        username.append(firstName);
        username.append(".");
        username.append(lastName);

        String baseUsername = username.toString();
        int i = 1;
        String finalUsername = username.toString();

        while(trainerDAO.getAllTrainers().values().stream()
                .anyMatch(t -> !(t.getUserId() == userId) && finalUsername.equals(t.getUsername()))) {
            username = new StringBuilder(baseUsername + i);
            i++;
        }
        return username.toString();
    }
}
