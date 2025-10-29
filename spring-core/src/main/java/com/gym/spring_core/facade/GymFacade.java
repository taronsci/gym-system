package com.gym.spring_core.facade;

import com.gym.spring_core.dto.TrainingDTO;
import com.gym.spring_core.dto.UserDTO;
import com.gym.spring_core.model.Trainee;
import com.gym.spring_core.model.Trainer;
import com.gym.spring_core.model.Training;
import com.gym.spring_core.service.TraineeService;
import com.gym.spring_core.service.TrainerService;
import com.gym.spring_core.service.TrainingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GymFacade {
    private final TrainingService trainingService;
    private final TraineeService traineeService;
    private final TrainerService trainerService;

    @Autowired
    public GymFacade(TrainingService trainingService, TraineeService traineeService, TrainerService trainerService){
        this.traineeService = traineeService;
        this.trainingService = trainingService;
        this.trainerService = trainerService;
    }

    //trainee
    public void createTrainee(UserDTO userDTO) {
        traineeService.createTrainee(userDTO);
    }

    public boolean updateTrainee(String username, UserDTO userDTO) {
        return traineeService.updateTrainee(username,userDTO);
    }

    public long deleteTrainee(String username) {
        return traineeService.deleteTrainee(username);
    }

    public Optional<Trainee> selectTrainee(String username) {
        return traineeService.selectTrainee(username);
    }

    //trainer
    public void createTrainer(UserDTO userDTO) {
        trainerService.createTrainer(userDTO);
    }

    public boolean updateTrainer(String username, UserDTO userDTO) {
        return trainerService.updateTrainer(username,userDTO);
    }

    public Optional<Trainer> selectTrainer(String username) {
        return trainerService.selectTrainer(username);
    }

    //training
    public void createTraining(TrainingDTO trainingDTO) {
        trainingService.createTraining(trainingDTO);
    }

    public Optional<Training> selectTraining() {
//        return trainerService.selectTrainer();
        return Optional.empty();
    }


}
