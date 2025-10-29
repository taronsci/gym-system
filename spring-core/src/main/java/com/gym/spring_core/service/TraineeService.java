package com.gym.spring_core.service;

import com.gym.spring_core.dao.TraineeDAO;
import com.gym.spring_core.dto.UserDTO;
import com.gym.spring_core.model.Trainee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class TraineeService {

    private TraineeDAO traineeDAO;
    private NumberGenerator numberGenerator;

    @Autowired
    public TraineeService(TraineeDAO traineeDAO){
        this.traineeDAO = traineeDAO;
    }

    @Autowired
    public void setGenerator(NumberGenerator numberGenerator) {
        this.numberGenerator = numberGenerator;
    }

    public void createTrainee(UserDTO userDTO){
        Trainee newTrainee = new Trainee();
        newTrainee.setUserId(numberGenerator.generateId());
        newTrainee.setFirstName(userDTO.firstName());
        newTrainee.setLastName(userDTO.lastName());

        newTrainee.setPassword(numberGenerator.generatePassword());
        newTrainee.setDayOfBirth(userDTO.dayOfBirth());
        newTrainee.setAddress(userDTO.address());

        StringBuilder username = new StringBuilder();
        username.append(userDTO.firstName());
        username.append(".");
        username.append(userDTO.lastName());

        String baseUsername = username.toString();
        int i = 1;
        while(traineeDAO.getTrainee(username.toString()).isPresent()) {
            username = new StringBuilder(baseUsername + i);
            i++;
        }

        newTrainee.setUsername(username.toString());

        traineeDAO.addTrainee(newTrainee);
    }

    public boolean updateTrainee(String username, UserDTO userDTO) {
        Optional<Trainee> profile = selectTrainee(username);
        if(profile.isEmpty())
            return false;

        //what to allow to update???
        traineeDAO.updateTrainee(username, profile.get());
        return true;
    }

    public long deleteTrainee(String username) {
        Optional<Trainee> profile = selectTrainee(username);
        if(profile.isEmpty())
            return -1;

        return traineeDAO.removeTrainee(username).getUserId();
    }

    public Optional<Trainee> selectTrainee(String username) {
        return traineeDAO.getTrainee(username);
    }

}
