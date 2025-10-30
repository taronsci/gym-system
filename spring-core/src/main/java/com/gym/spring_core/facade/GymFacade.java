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
    public Long createTrainee(UserDTO userDTO) {
        return traineeService.createTrainee(userDTO);
    }

    public boolean updateTrainee(Long userId, UserDTO userDTO) {
        return traineeService.updateTrainee(userId,userDTO);
    }

    public Optional<String> deleteTrainee(Long userId) {
        return traineeService.deleteTrainee(userId);
    }

    public Optional<Trainee> selectTrainee(Long userId) {
        return traineeService.selectTrainee(userId);
    }

    //trainer
    public Long createTrainer(UserDTO userDTO) {
        return trainerService.createTrainer(userDTO);
    }

    public boolean updateTrainer(Long userId, UserDTO userDTO) {
        return trainerService.updateTrainer(userId, userDTO);
    }

    public Optional<Trainer> selectTrainer(Long userId) {
        return trainerService.selectTrainer(userId);
    }

    //training
    public void createTraining(TrainingDTO trainingDTO) {
        trainingService.createTraining(trainingDTO);
    }

    public Optional<Training> selectTraining(long trainerId, long traineeId) {
        return trainingService.selectTraining(trainerId, traineeId);
    }
}
